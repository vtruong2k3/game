/**
 * Game Engine — pure dice randomization and settlement calculation.
 *
 * All functions are stateless so they can be unit-tested independently.
 *
 * Requirements: 9.1–9.6, 10.1–10.4
 */
import { InternalServerErrorException } from '@nestjs/common';
import { GateType } from '@prisma/client';
import { randomInt } from 'crypto';

export const GATES: GateType[] = [
  GateType.BAU,
  GateType.CUA,
  GateType.TOM,
  GateType.CA,
  GateType.GA,
  GateType.NAI,
];

export interface DiceResult {
  dice1: GateType;
  dice2: GateType;
  dice3: GateType;
}

export interface BetInput {
  id: string;
  userId: string;
  gate: GateType;
  amount: number;
}

export interface BetSettlement {
  betId: string;
  userId: string;
  gate: GateType;
  amount: number;
  matchedCount: number; // 0, 1, 2, or 3
  payout: number; // credits to wallet (0 if lost)
  profit: number; // net for this bet (positive=win, negative=loss)
  won: boolean;
}

/**
 * Generates 3 dice using Node's cryptographically secure randomInt.
 * NEVER falls back to Math.random (Req 9.1, 9.5).
 * Throws InternalServerErrorException if the crypto source fails (Req 9.5).
 */
export function rollDice(): DiceResult {
  try {
    return {
      dice1: GATES[randomInt(0, 6)],
      dice2: GATES[randomInt(0, 6)],
      dice3: GATES[randomInt(0, 6)],
    };
  } catch {
    // Do NOT fall back to a weaker source (Req 9.5)
    throw new InternalServerErrorException(
      'Cryptographic random source failed',
    );
  }
}

/**
 * Pure settlement function — computes payout for each bet against dice.
 *
 * Formula (Req 10.2, 10.3, Property 8):
 *   matched = count(dice == bet.gate)
 *   if matched > 0: payout = amount + amount * matched (stake refund + winnings)
 *   else:           payout = 0 (stake already debited at placement)
 *
 * Returns one BetSettlement per bet. No DB/side-effects here.
 */
export function settleBets(
  bets: BetInput[],
  dice: DiceResult,
): BetSettlement[] {
  const diceArr = [dice.dice1, dice.dice2, dice.dice3];
  return bets.map((bet) => {
    const matchedCount = diceArr.filter((d) => d === bet.gate).length;
    if (matchedCount > 0) {
      const winnings = bet.amount * matchedCount;
      const payout = bet.amount + winnings; // stake refund + winnings
      return {
        betId: bet.id,
        userId: bet.userId,
        gate: bet.gate,
        amount: bet.amount,
        matchedCount,
        payout,
        profit: winnings,
        won: true,
      };
    } else {
      return {
        betId: bet.id,
        userId: bet.userId,
        gate: bet.gate,
        amount: bet.amount,
        matchedCount: 0,
        payout: 0,
        profit: -bet.amount,
        won: false,
      };
    }
  });
}

/**
 * Aggregates bet settlements per user into a net win/loss summary.
 */
export function aggregateByUser(
  settlements: BetSettlement[],
): Map<string, { totalBet: number; totalPayout: number; netResult: number }> {
  const map = new Map<
    string,
    { totalBet: number; totalPayout: number; netResult: number }
  >();
  for (const s of settlements) {
    const existing = map.get(s.userId) ?? {
      totalBet: 0,
      totalPayout: 0,
      netResult: 0,
    };
    existing.totalBet += s.amount;
    existing.totalPayout += s.payout;
    existing.netResult += s.profit;
    map.set(s.userId, existing);
  }
  return map;
}
