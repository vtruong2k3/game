import { GateType } from '@prisma/client';
import { aggregateByUser, BetInput, rollDice, settleBets } from './game.engine';

describe('Game Engine', () => {
  describe('rollDice', () => {
    it('should generate 3 dice gates', () => {
      const dice = rollDice();
      expect(dice).toHaveProperty('dice1');
      expect(dice).toHaveProperty('dice2');
      expect(dice).toHaveProperty('dice3');
      expect(Object.values(GateType)).toContain(dice.dice1);
      expect(Object.values(GateType)).toContain(dice.dice2);
      expect(Object.values(GateType)).toContain(dice.dice3);
    });
  });

  describe('settleBets', () => {
    it('should calculate 0 payout and negative profit for a losing bet', () => {
      const bets: BetInput[] = [
        { id: '1', userId: 'user1', gate: GateType.BAU, amount: 100 },
      ];
      const dice = {
        dice1: GateType.CUA,
        dice2: GateType.TOM,
        dice3: GateType.CA,
      };
      const result = settleBets(bets, dice);

      expect(result).toHaveLength(1);
      expect(result[0]).toEqual({
        betId: '1',
        userId: 'user1',
        gate: GateType.BAU,
        amount: 100,
        matchedCount: 0,
        payout: 0,
        profit: -100,
        won: false,
      });
    });

    it('should calculate correct payout for 1 match (stake refund + 1x winnings)', () => {
      const bets: BetInput[] = [
        { id: '2', userId: 'user1', gate: GateType.BAU, amount: 100 },
      ];
      const dice = {
        dice1: GateType.BAU,
        dice2: GateType.TOM,
        dice3: GateType.CA,
      };
      const result = settleBets(bets, dice);

      expect(result[0].matchedCount).toBe(1);
      expect(result[0].payout).toBe(200); // 100 original + 100 win
      expect(result[0].profit).toBe(100);
      expect(result[0].won).toBe(true);
    });

    it('should calculate correct payout for 2 matches', () => {
      const bets: BetInput[] = [
        { id: '3', userId: 'user1', gate: GateType.BAU, amount: 100 },
      ];
      const dice = {
        dice1: GateType.BAU,
        dice2: GateType.BAU,
        dice3: GateType.CA,
      };
      const result = settleBets(bets, dice);

      expect(result[0].matchedCount).toBe(2);
      expect(result[0].payout).toBe(300); // 100 original + 200 win
      expect(result[0].profit).toBe(200);
      expect(result[0].won).toBe(true);
    });

    it('should calculate correct payout for 3 matches', () => {
      const bets: BetInput[] = [
        { id: '4', userId: 'user1', gate: GateType.BAU, amount: 100 },
      ];
      const dice = {
        dice1: GateType.BAU,
        dice2: GateType.BAU,
        dice3: GateType.BAU,
      };
      const result = settleBets(bets, dice);

      expect(result[0].matchedCount).toBe(3);
      expect(result[0].payout).toBe(400); // 100 original + 300 win
      expect(result[0].profit).toBe(300);
      expect(result[0].won).toBe(true);
    });
  });

  describe('aggregateByUser', () => {
    it('should aggregate multiple bets correctly for one user', () => {
      const bets: BetInput[] = [
        { id: '1', userId: 'user1', gate: GateType.BAU, amount: 100 },
        { id: '2', userId: 'user1', gate: GateType.CUA, amount: 50 },
      ];
      // Dice: 1 BAU, 0 CUA
      const dice = {
        dice1: GateType.BAU,
        dice2: GateType.TOM,
        dice3: GateType.CA,
      };

      const settlements = settleBets(bets, dice);
      const agg = aggregateByUser(settlements);

      expect(agg.get('user1')).toBeDefined();
      expect(agg.get('user1')!.totalBet).toBe(150);
      expect(agg.get('user1')!.totalPayout).toBe(200); // 200 from BAU, 0 from CUA
      expect(agg.get('user1')!.netResult).toBe(50); // (+100) from BAU + (-50) from CUA
    });
  });
});
