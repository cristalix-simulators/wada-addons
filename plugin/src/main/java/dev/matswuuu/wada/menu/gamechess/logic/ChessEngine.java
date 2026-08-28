package dev.matswuuu.wada.menu.gamechess.logic;

import dev.matswuuu.wada.menu.gamechess.data.ChessColor;
import dev.matswuuu.wada.menu.gamechess.data.GameChessStatus;
import dev.matswuuu.wada.menu.gamechess.data.Move;
import dev.matswuuu.wada.menu.gamechess.data.Pieces;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ChessEngine {

    public static final int BOARD_SIZE = 8;

    private static final int CASTLE_WK = 1;
    private static final int CASTLE_WQ = 2;
    private static final int CASTLE_BK = 4;
    private static final int CASTLE_BQ = 8;

    private static final int[] CASTLE_MASK = new int[64];

    static {
        Arrays.fill(CASTLE_MASK, 15);
        CASTLE_MASK[0] &= ~CASTLE_BQ;
        CASTLE_MASK[4] &= ~(CASTLE_BK | CASTLE_BQ);
        CASTLE_MASK[7] &= ~CASTLE_BK;
        CASTLE_MASK[56] &= ~CASTLE_WQ;
        CASTLE_MASK[60] &= ~(CASTLE_WK | CASTLE_WQ);
        CASTLE_MASK[63] &= ~CASTLE_WK;
    }

    private static final int[][] KNIGHT_DELTAS = {{1, 2}, {2, 1}, {2, -1}, {1, -2}, {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}};
    private static final int[][] BISHOP_DELTAS = {{1, 1}, {1, -1}, {-1, -1}, {-1, 1}};
    private static final int[][] ROOK_DELTAS = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
    private static final int[][] ALL_DELTAS;

    static {
        ALL_DELTAS = new int[BISHOP_DELTAS.length + ROOK_DELTAS.length][];
        int i = 0;
        for (int[] d : BISHOP_DELTAS) ALL_DELTAS[i++] = d;
        for (int[] d : ROOK_DELTAS) ALL_DELTAS[i++] = d;
    }

    private final int[] board = new int[64];
    private int turn;
    private int castlingRights;
    private int enPassantTarget = -1;
    private int plyCount;
    private Move lastMove;
    private final List<Undo> undoStack = new ArrayList<>();

    public void reset() {
        for (int i = 0; i < 64; i++) {
            board[i] = Pieces.EMPTY;
        }
        board[0] = Pieces.of(Pieces.BLACK, Pieces.ROOK);
        board[1] = Pieces.of(Pieces.BLACK, Pieces.KNIGHT);
        board[2] = Pieces.of(Pieces.BLACK, Pieces.BISHOP);
        board[3] = Pieces.of(Pieces.BLACK, Pieces.QUEEN);
        board[4] = Pieces.of(Pieces.BLACK, Pieces.KING);
        board[5] = Pieces.of(Pieces.BLACK, Pieces.BISHOP);
        board[6] = Pieces.of(Pieces.BLACK, Pieces.KNIGHT);
        board[7] = Pieces.of(Pieces.BLACK, Pieces.ROOK);
        for (int x = 0; x < 8; x++) {
            board[8 + x] = Pieces.of(Pieces.BLACK, Pieces.PAWN);
            board[48 + x] = Pieces.of(Pieces.WHITE, Pieces.PAWN);
        }
        board[56] = Pieces.of(Pieces.WHITE, Pieces.ROOK);
        board[57] = Pieces.of(Pieces.WHITE, Pieces.KNIGHT);
        board[58] = Pieces.of(Pieces.WHITE, Pieces.BISHOP);
        board[59] = Pieces.of(Pieces.WHITE, Pieces.QUEEN);
        board[60] = Pieces.of(Pieces.WHITE, Pieces.KING);
        board[61] = Pieces.of(Pieces.WHITE, Pieces.BISHOP);
        board[62] = Pieces.of(Pieces.WHITE, Pieces.KNIGHT);
        board[63] = Pieces.of(Pieces.WHITE, Pieces.ROOK);

        turn = Pieces.WHITE;
        castlingRights = 15;
        enPassantTarget = -1;
        plyCount = 0;
        lastMove = null;
        undoStack.clear();
    }

    public int[] getBoard() {
        return board;
    }

    public int sideToMove() {
        return turn;
    }

    public Move getLastMove() {
        return lastMove;
    }

    public int getPlyCount() {
        return plyCount;
    }

    public boolean inCheck(ChessColor color) {
        return isSquareAttacked(kingSquare(color.ordinal()), color.opposite().ordinal());
    }

    public boolean inCheck(int color) {
        return isSquareAttacked(kingSquare(color), 1 - color);
    }

    public List<Move> legalMoves() {
        return legalMoves(turn);
    }

    List<Move> legalMoves(int color) {
        List<Move> pseudo = new ArrayList<>();
        generatePseudoLegalMoves(color, pseudo);

        List<Move> legal = new ArrayList<>(pseudo.size());
        for (Move move : pseudo) {
            applyMove(move);
            boolean legal_ = !isSquareAttacked(kingSquare(color), 1 - color);
            undoMove();
            if (legal_) {
                legal.add(move);
            }
        }
        return legal;
    }

    public List<Move> legalMovesFrom(int square) {
        List<Move> result = new ArrayList<>();
        for (Move move : legalMoves()) {
            if (move.getFrom() == square) {
                result.add(move);
            }
        }
        return result;
    }

    public boolean isLegal(Move move) {
        for (Move legal : legalMoves()) {
            if (legal.equals(move)) {
                return true;
            }
        }
        return false;
    }

    public boolean makeMove(Move move) {
        if (!isLegal(move)) {
            return false;
        }
        applyMove(move);
        return true;
    }

    void applyMove(Move move) {
        int from = move.getFrom();
        int to = move.getTo();
        int piece = board[from];
        int color = Pieces.colorOf(piece);
        int type = Pieces.typeOf(piece);

        Undo undo = new Undo();
        undo.move = move;
        undo.capturedPiece = board[to];
        undo.capturedSquare = to;
        undo.castlingRights = castlingRights;
        undo.enPassantTarget = enPassantTarget;
        undo.lastMove = lastMove;
        undoStack.add(undo);

        board[to] = piece;
        board[from] = Pieces.EMPTY;

        if (type == Pieces.PAWN) {
            if (move.isEnPassant()) {
                int capturedSquare = color == Pieces.WHITE ? to + 8 : to - 8;
                undo.capturedPiece = board[capturedSquare];
                undo.capturedSquare = capturedSquare;
                board[capturedSquare] = Pieces.EMPTY;
            } else if (move.isDoublePush()) {
                enPassantTarget = (from + to) / 2;
            }
            if (move.getPromotion() != 0) {
                board[to] = Pieces.of(color, move.getPromotion());
            }
        } else if (type == Pieces.KING && move.isCastling()) {
            if (to > from) {
                board[to - 1] = board[to + 1];
                board[to + 1] = Pieces.EMPTY;
            } else {
                board[to + 1] = board[to - 2];
                board[to - 2] = Pieces.EMPTY;
            }
        }

        if (!move.isDoublePush()) {
            enPassantTarget = -1;
        }
        castlingRights &= CASTLE_MASK[from] & CASTLE_MASK[to];

        turn = 1 - turn;
        plyCount++;
        lastMove = move;
    }

    void undoMove() {
        Undo undo = undoStack.remove(undoStack.size() - 1);
        Move move = undo.move;
        int from = move.getFrom();
        int to = move.getTo();
        int movedPiece = board[to];

        if (move.isEnPassant()) {
            board[to] = Pieces.EMPTY;
            board[undo.capturedSquare] = undo.capturedPiece;
        } else {
            board[to] = undo.capturedPiece;
        }

        if (move.getPromotion() != 0) {
            board[from] = Pieces.of(Pieces.colorOf(movedPiece), Pieces.PAWN);
        } else {
            board[from] = movedPiece;
        }

        if (move.isCastling()) {
            if (to > from) {
                board[to + 1] = board[to - 1];
                board[to - 1] = Pieces.EMPTY;
            } else {
                board[to - 2] = board[to + 1];
                board[to + 1] = Pieces.EMPTY;
            }
        }

        turn = 1 - turn;
        castlingRights = undo.castlingRights;
        enPassantTarget = undo.enPassantTarget;
        lastMove = undo.lastMove;
        plyCount--;
    }

    public GameChessStatus getStatus() {
        if (legalMoves().isEmpty()) {
            return inCheck(sideToMove()) ? GameChessStatus.CHECKMATE : GameChessStatus.STALEMATE;
        }
        if (isInsufficientMaterial()) {
            return GameChessStatus.INSUFFICIENT_MATERIAL;
        }
        return GameChessStatus.ONGOING;
    }

    public ChessColor getWinner() {
        return turn == Pieces.WHITE ? ChessColor.BLACK : ChessColor.WHITE;
    }

    private boolean isInsufficientMaterial() {
        int minors = 0;
        for (int s = 0; s < 64; s++) {
            int piece = board[s];
            if (piece == Pieces.EMPTY) continue;
            int type = Pieces.typeOf(piece);
            if (type == Pieces.PAWN || type == Pieces.ROOK || type == Pieces.QUEEN) return false;
            if (type == Pieces.KNIGHT || type == Pieces.BISHOP) {
                minors++;
                if (minors > 1) return false;
            }
        }
        return true;
    }

    public int kingSquare(int color) {
        int king = Pieces.of(color, Pieces.KING);
        for (int s = 0; s < 64; s++) {
            if (board[s] == king) {
                return s;
            }
        }
        throw new IllegalStateException("King not found on the board");
    }

    private void generatePseudoLegalMoves(int color, List<Move> moves) {
        for (int s = 0; s < 64; s++) {
            int piece = board[s];
            if (piece == Pieces.EMPTY || Pieces.colorOf(piece) != color) continue;
            switch (Pieces.typeOf(piece)) {
                case Pieces.PAWN:
                    generatePawnMoves(s, color, moves);
                    break;
                case Pieces.KNIGHT:
                    generateStepMoves(s, KNIGHT_DELTAS, color, moves);
                    break;
                case Pieces.BISHOP:
                    generateSliderMoves(s, BISHOP_DELTAS, color, moves);
                    break;
                case Pieces.ROOK:
                    generateSliderMoves(s, ROOK_DELTAS, color, moves);
                    break;
                case Pieces.QUEEN:
                    generateSliderMoves(s, ALL_DELTAS, color, moves);
                    break;
                case Pieces.KING:
                    generateStepMoves(s, ALL_DELTAS, color, moves);
                    generateCastlingMoves(color, moves);
                    break;
                default:
                    break;
            }
        }
    }

    private void generatePawnMoves(int s, int color, List<Move> moves) {
        int step = color == Pieces.WHITE ? -8 : 8;
        int startRank = color == Pieces.WHITE ? 6 : 1;
        int promotionRank = color == Pieces.WHITE ? 0 : 7;

        int oneForward = s + step;
        if (board[oneForward] == Pieces.EMPTY) {
            addPawnMove(s, oneForward, promotionRank, moves);
            if ((s >> 3) == startRank) {
                int twoForward = oneForward + step;
                if (board[twoForward] == Pieces.EMPTY) {
                    moves.add(new Move(s, twoForward, 0, false, false, true));
                }
            }
        }

        int file = s & 7;
        for (int dx = -1; dx <= 1; dx += 2) {
            int targetFile = file + dx;
            if (targetFile < 0 || targetFile > 7) continue;
            int target = oneForward + dx;
            int targetPiece = board[target];
            if (targetPiece != Pieces.EMPTY && Pieces.colorOf(targetPiece) != color) {
                addPawnMove(s, target, promotionRank, moves);
            } else if (target == enPassantTarget) {
                moves.add(new Move(s, target, 0, false, true, false));
            }
        }
    }

    private void addPawnMove(int from, int to, int promotionRank, List<Move> moves) {
        if ((to >> 3) == promotionRank) {
            moves.add(new Move(from, to, Pieces.QUEEN));
            moves.add(new Move(from, to, Pieces.ROOK));
            moves.add(new Move(from, to, Pieces.BISHOP));
            moves.add(new Move(from, to, Pieces.KNIGHT));
        } else {
            moves.add(new Move(from, to));
        }
    }

    private void generateStepMoves(int s, int[][] deltas, int color, List<Move> moves) {
        int file = s & 7;
        int rank = s >> 3;
        for (int[] delta : deltas) {
            int x = file + delta[0];
            int y = rank + delta[1];
            if (x < 0 || x > 7 || y < 0 || y > 7) continue;
            int target = y * 8 + x;
            int targetPiece = board[target];
            if (targetPiece != Pieces.EMPTY && Pieces.colorOf(targetPiece) == color) continue;
            moves.add(new Move(s, target));
        }
    }

    private void generateCastlingMoves(int color, List<Move> moves) {
        if (color == Pieces.WHITE) {
            if ((castlingRights & CASTLE_WK) != 0
                    && board[61] == Pieces.EMPTY && board[62] == Pieces.EMPTY
                    && board[63] == Pieces.of(Pieces.WHITE, Pieces.ROOK)
                    && !isSquareAttacked(60, Pieces.BLACK)
                    && !isSquareAttacked(61, Pieces.BLACK)
                    && !isSquareAttacked(62, Pieces.BLACK)) {
                moves.add(new Move(60, 62, 0, true, false, false));
            }
            if ((castlingRights & CASTLE_WQ) != 0
                    && board[59] == Pieces.EMPTY && board[58] == Pieces.EMPTY && board[57] == Pieces.EMPTY
                    && board[56] == Pieces.of(Pieces.WHITE, Pieces.ROOK)
                    && !isSquareAttacked(60, Pieces.BLACK)
                    && !isSquareAttacked(59, Pieces.BLACK)
                    && !isSquareAttacked(58, Pieces.BLACK)) {
                moves.add(new Move(60, 58, 0, true, false, false));
            }
        } else {
            if ((castlingRights & CASTLE_BK) != 0
                    && board[5] == Pieces.EMPTY && board[6] == Pieces.EMPTY
                    && board[7] == Pieces.of(Pieces.BLACK, Pieces.ROOK)
                    && !isSquareAttacked(4, Pieces.WHITE)
                    && !isSquareAttacked(5, Pieces.WHITE)
                    && !isSquareAttacked(6, Pieces.WHITE)) {
                moves.add(new Move(4, 6, 0, true, false, false));
            }
            if ((castlingRights & CASTLE_BQ) != 0
                    && board[3] == Pieces.EMPTY && board[2] == Pieces.EMPTY && board[1] == Pieces.EMPTY
                    && board[0] == Pieces.of(Pieces.BLACK, Pieces.ROOK)
                    && !isSquareAttacked(4, Pieces.WHITE)
                    && !isSquareAttacked(3, Pieces.WHITE)
                    && !isSquareAttacked(2, Pieces.WHITE)) {
                moves.add(new Move(4, 2, 0, true, false, false));
            }
        }
    }

    private void generateSliderMoves(int s, int[][] deltas, int color, List<Move> moves) {
        int file = s & 7;
        int rank = s >> 3;
        for (int[] delta : deltas) {
            int x = file + delta[0];
            int y = rank + delta[1];
            while (x >= 0 && x <= 7 && y >= 0 && y <= 7) {
                int target = y * 8 + x;
                int targetPiece = board[target];
                if (targetPiece == Pieces.EMPTY) {
                    moves.add(new Move(s, target));
                } else {
                    if (Pieces.colorOf(targetPiece) != color) {
                        moves.add(new Move(s, target));
                    }
                    break;
                }
                x += delta[0];
                y += delta[1];
            }
        }
    }

    private boolean isSquareAttacked(int square, int byColor) {
        int file = square & 7;
        int rank = square >> 3;

        int pawnRank = byColor == Pieces.WHITE ? rank + 1 : rank - 1;
        if (pawnRank >= 0 && pawnRank <= 7) {
            int pawn = Pieces.of(byColor, Pieces.PAWN);
            if (file > 0 && board[pawnRank * 8 + file - 1] == pawn) return true;
            if (file < 7 && board[pawnRank * 8 + file + 1] == pawn) return true;
        }

        int knight = Pieces.of(byColor, Pieces.KNIGHT);
        for (int[] delta : KNIGHT_DELTAS) {
            int x = file + delta[0];
            int y = rank + delta[1];
            if (x >= 0 && x <= 7 && y >= 0 && y <= 7 && board[y * 8 + x] == knight) return true;
        }

        int king = Pieces.of(byColor, Pieces.KING);
        for (int[] delta : ALL_DELTAS) {
            int x = file + delta[0];
            int y = rank + delta[1];
            if (x >= 0 && x <= 7 && y >= 0 && y <= 7 && board[y * 8 + x] == king) return true;
        }

        for (int[] delta : BISHOP_DELTAS) {
            if (rayAttacked(file, rank, delta[0], delta[1], byColor, Pieces.BISHOP)) return true;
        }
        for (int[] delta : ROOK_DELTAS) {
            if (rayAttacked(file, rank, delta[0], delta[1], byColor, Pieces.ROOK)) return true;
        }
        return false;
    }

    private boolean rayAttacked(int file, int rank, int dx, int dy, int byColor, int sliderType) {
        int x = file + dx;
        int y = rank + dy;
        while (x >= 0 && x <= 7 && y >= 0 && y <= 7) {
            int piece = board[y * 8 + x];
            if (piece != Pieces.EMPTY) {
                if (Pieces.colorOf(piece) != byColor) return false;
                int type = Pieces.typeOf(piece);
                return type == sliderType || type == Pieces.QUEEN;
            }
            x += dx;
            y += dy;
        }
        return false;
    }

    private static final class Undo {
        Move move;
        int capturedPiece;
        int capturedSquare;
        int castlingRights;
        int enPassantTarget;
        Move lastMove;
    }

}
