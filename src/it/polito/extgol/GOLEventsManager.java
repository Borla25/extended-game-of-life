package it.polito.extgol;

/**
 * Utility class for applying specific event effects in the Extended Game of Life.
 * 
 * This class provides static methods corresponding to each {@link EventType},
 * encapsulating the behavior that should be applied to {@link Cell} instances
 * when that event is triggered during the simulation.
 */
public class GOLEventsManager {

    /**
     * Applies the BLOOM effect to a cell.
     * 
     * If the cell is alive, it gains +2 life points.
     *
     * @param cell The cell to which the BLOOM event should be applied.
     */
    public static void bloom(Cell cell) {
        if (cell.isAlive()) {
            cell.addLifePoints(2);
        }
    }

    /**
     * Applies the FAMINE effect to a cell.
     * 
     * If the cell is alive, it loses 1 life point.
     *
     * @param cell The cell to which the FAMINE event should be applied.
     */
    public static void famine(Cell cell) {
        if (cell.isAlive()) {
            cell.addLifePoints(-1);
        }
    }

     /**
     * Applies the CATACLYSM effect to a cell.
     * 
     * If the cell is alive, its life points are set to 0.
     *
     * @param cell The cell to which the CATACLYSM event should be applied.
     */
    public static void cataclysm(Cell cell) {
        if (cell.isAlive()) {
            cell.setLifePoints(0);
        }
    }

    /**
     * Applies the BLOOD_MOON effect to a cell.
     * 
     * If the cell is alive and has VAMPIRE mood, it attacks neighboring
     * HEALER cells: converting them to VAMPIRE, stealing 1 life point,
     * and gaining 1 life point per converted cell.
     *
     * @param cell The cell to which the BLOOD_MOON event should be applied.
     */
    public static void bloodMoon(Cell cell) {
        if (cell.isAlive() && cell.getMood() == CellMood.VAMPIRE) {
            cell.getNeighbors().stream()
                .map(Tile::getCell)
                .filter(Cell::isAlive)
                .filter(neighbor -> neighbor.getMood() == CellMood.HEALER)
                .forEach(neighbor -> {
                    neighbor.setMood(CellMood.VAMPIRE);
                    neighbor.addLifePoints(-1);
                    cell.addLifePoints(1);
                });
        }
    }

    /**
     * Applies the SANCTUARY effect to a cell.
     * 
     * - If the cell is a HEALER, it gains +1 life point.
     * - If the cell is a VAMPIRE, it is pacified and becomes NAIVE.
     *
     * @param cell The cell to which the SANCTUARY event should be applied.
     */
    public static void sanctuary(Cell cell) {
        if (cell.getMood() == CellMood.HEALER) {
            cell.addLifePoints(1);
        } else if (cell.getMood() == CellMood.VAMPIRE) {
            cell.setMood(CellMood.NAIVE);
        }
    }
}
