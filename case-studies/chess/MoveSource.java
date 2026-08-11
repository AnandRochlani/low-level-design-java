/**
 * THE AI HOOK.
 *
 * Game asks a MoveSource for the next move. A human at a keyboard and a
 * search engine are the same shape from Game's point of view, so Game
 * never learns which one is thinking.
 */
interface MoveSource {
    Move nextMove(Board board, Color color);
}
