package com.romadr.solitaire;

import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic one-step move generator for a recognized Klondike Draw Three
 * position. It deliberately returns a plan, not screen coordinates: the
 * vision layer must map the selected cards to verified touch targets.
 */
public final class KlondikeMovePlanner {
    public enum Type {
        WASTE_TO_FOUNDATION, WASTE_TO_TABLEAU,
        TABLEAU_TO_FOUNDATION, TABLEAU_SEQUENCE,
        DRAW_THREE, RECYCLE_WASTE
    }

    public static final class Move {
        public final Type type;
        public final int source;
        public final int destination;
        public final int sourceIndex;
        public final int score;

        Move(Type type, int source, int destination, int sourceIndex, int score) {
            this.type = type;
            this.source = source;
            this.destination = destination;
            this.sourceIndex = sourceIndex;
            this.score = score;
        }

        @Override public String toString() {
            return type + " source=" + source + " destination=" + destination
                    + " index=" + sourceIndex + " score=" + score;
        }
    }

    /** Returns legal candidates in descending heuristic priority. */
    public static List<Move> candidates(KlondikeGame game) {
        List<Move> moves = new ArrayList<>();
        KlondikeGame.Card waste = game.wasteTop();
        if (waste != null) {
            for (int f = 0; f < 4; f++) {
                KlondikeGame.Card top = game.foundationTop(f);
                if (foundationLegal(waste, top))
                    moves.add(new Move(Type.WASTE_TO_FOUNDATION, -1, f, -1, 100));
            }
            for (int dst = 0; dst < 7; dst++) {
                KlondikeGame.Card target = game.tableauTop(dst);
                if (tableauLegal(waste, target, game.tableau[dst].isEmpty()))
                    moves.add(new Move(Type.WASTE_TO_TABLEAU, -1, dst, -1, 65));
            }
        }

        for (int src = 0; src < 7; src++) {
            List<KlondikeGame.Card> pile = game.tableau[src];
            if (pile.isEmpty()) continue;
            int firstFaceUp = pile.size() - 1;
            while (firstFaceUp > 0 && pile.get(firstFaceUp - 1).faceUp) firstFaceUp--;
            for (int index = firstFaceUp; index < pile.size(); index++) {
                KlondikeGame.Card moving = pile.get(index);
                if (!moving.faceUp) continue;
                for (int dst = 0; dst < 7; dst++) {
                    if (src == dst) continue;
                    boolean empty = game.tableau[dst].isEmpty();
                    KlondikeGame.Card target = game.tableauTop(dst);
                    if (tableauLegal(moving, target, empty)) {
                        int score = 50;
                        if (index == firstFaceUp && firstFaceUp > 0) score += 35;
                        if (empty && moving.rank == 13) score += 5;
                        moves.add(new Move(Type.TABLEAU_SEQUENCE, src, dst, index, score));
                    }
                }
            }
            KlondikeGame.Card top = game.tableauTop(src);
            for (int f = 0; f < 4; f++) {
                if (foundationLegal(top, game.foundationTop(f)))
                    moves.add(new Move(Type.TABLEAU_TO_FOUNDATION, src, f,
                            pile.size() - 1, 90));
            }
        }

        if (!game.stock.isEmpty())
            moves.add(new Move(Type.DRAW_THREE, -1, -1, -1, 20));
        else if (!game.waste.isEmpty())
            moves.add(new Move(Type.RECYCLE_WASTE, -1, -1, -1, 10));

        moves.sort((a, b) -> Integer.compare(b.score, a.score));
        return moves;
    }

    /** Best currently available candidate, or null when no action exists. */
    public static Move bestMove(KlondikeGame game) {
        List<Move> moves = candidates(game);
        return moves.isEmpty() ? null : moves.get(0);
    }

    private static boolean tableauLegal(KlondikeGame.Card moving,
                                        KlondikeGame.Card target, boolean empty) {
        if (moving == null || !moving.faceUp) return false;
        if (empty) return moving.rank == 13;
        return target != null && target.faceUp
                && moving.isRed() != target.isRed()
                && moving.rank == target.rank - 1;
    }

    private static boolean foundationLegal(KlondikeGame.Card moving,
                                            KlondikeGame.Card top) {
        if (moving == null || !moving.faceUp) return false;
        return top == null ? moving.rank == 1
                : moving.suit == top.suit && moving.rank == top.rank + 1;
    }

    private KlondikeMovePlanner() {}
}
