package it.polito.extgol.customtests;

import static org.junit.Assert.*;

import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;

import org.junit.AfterClass;
import org.junit.Before;
import org.junit.Test;

import it.polito.extgol.Board;
import it.polito.extgol.Cell;
import it.polito.extgol.Coord;
import it.polito.extgol.ExtendedGameOfLife;
import it.polito.extgol.Game;
import it.polito.extgol.Generation;
import it.polito.extgol.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import static it.polito.extgol.test.TestBranchUtils.assumeBranch;

public class ExtGOLR2GenerationSpecificBoardTests {

    /**
     * Set up a fresh database and game before each test.
     */
    @Before
    public void setUp() {
        clearDatabase();
    }

    /**
     * Deletes all rows in relevant tables to provide a clean state.
     * Ignores missing-table errors when schema hasn't been created yet.
     */
    private void clearDatabase() {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        for (String table : List.of("generation_state", "game", "generation", "board", "tile", "games")) {
            try {
                em.createNativeQuery("DELETE FROM " + table).executeUpdate();
            } catch (Exception e) {
                System.out.println(table + " does not exist!");
            }
        }
        tx.commit();
        em.close();
    }

    /**
     * Close JPA resources after all tests.
     */
    @AfterClass
    public static void closeDB() {
        JPAUtil.close();
    }

    // Analysis & Reporting
    @Test
    public void testR2CountCellsOnSpecificGeneration() {
        assumeBranch("R2");
        Game countGame = Game.create("CountGame", 10, 10);
        ExtendedGameOfLife countFacade = new ExtendedGameOfLife();

        // Place a glider at top-left: cells at (1,0),(2,1),(0,2),(1,2),(2,2) and cross
        // next to it
        List<Coord> coords = List.of(
                new Coord(1, 0),
                new Coord(2, 1),
                new Coord(0, 2),
                new Coord(1, 2),
                new Coord(4, 4),
                new Coord(6, 4),
                new Coord(4, 6),
                new Coord(6, 6),
                new Coord(5, 5),
                new Coord(2, 2));

        Generation.createInitial(countGame, countGame.getBoard(), coords);
        Game afterN = countFacade.run(countGame, 10);
        List<Generation> generations = afterN.getGenerations();

        assertEquals("Gen 0 should have count 10", 10, (int) countGame.getBoard().countCells(generations.get(0)));
        assertEquals("Gen 1 should have count 9", 9, (int) countGame.getBoard().countCells(generations.get(1)));
        assertEquals("Gen 5 should have count 12", 12, (int) countGame.getBoard().countCells(generations.get(5)));
        assertEquals("Gen 10 should have count 6", 6, (int) countGame.getBoard().countCells(generations.get(10)));

    }
    

    @Test
    public void testHighestEnergyCellOnSpecificGen() {
        assumeBranch("R2");
        Game energyGame = Game.create("CountGame", 10, 10);
        ExtendedGameOfLife energyFacade = new ExtendedGameOfLife();

        // Place a glider at top-left: cells at (1,0),(2,1),(0,2),(1,2),(2,2) and cross
        // next to it
        List<Coord> coords = List.of(
                new Coord(1, 0),
                new Coord(2, 1),
                new Coord(0, 2),
                new Coord(1, 2),
                new Coord(4, 4),
                new Coord(6, 4),
                new Coord(4, 6),
                new Coord(6, 6),
                new Coord(5, 5),
                new Coord(2, 2));

        Generation.createInitial(energyGame, energyGame.getBoard(), coords);

        // place an interactable tile
        Board.setInteractableTile(energyGame.getBoard(), new Coord(2, 2), 4);

        Game afterN = energyFacade.run(energyGame, 10);
        List<Generation> generations = afterN.getGenerations();

        Cell gen0HighestCell = energyGame.getBoard().getHighestEnergyCell(generations.get(0));
        Cell gen6HighestCell = energyGame.getBoard().getHighestEnergyCell(generations.get(6));
        Cell gen10HighestCell = energyGame.getBoard().getHighestEnergyCell(generations.get(10));

        assertEquals("Gen0 max value is wrong", 0, (int) generations.get(0).getEnergyStates().get(gen0HighestCell));
        assertEquals("Gen6 max value is wrong", 5, (int) generations.get(6).getEnergyStates().get(gen6HighestCell));
        assertEquals("Gen10 max value is wrong", 4, (int) generations.get(10).getEnergyStates().get(gen10HighestCell));

        assertTrue("Gen0 max cell is wrong", gen0HighestCell.getCoordinates().equals(new Coord(1, 0)));
        assertTrue("Gen0 max cell is wrong", gen6HighestCell.getCoordinates().equals(new Coord(5, 6))
                || gen6HighestCell.getCoordinates().equals(new Coord(6, 5))); // no policy is specied when lifepoints
                                                                              // are equal and distance is equal
        assertTrue("Gen0 max cell is wrong", gen10HighestCell.getCoordinates().equals(new Coord(4, 2)));

    }

    @Test
    public void testGetCellsByEnergyLevelSpecificGen() {
        assumeBranch("R2");
        Game energyGame = Game.create("CountGame", 10, 10);
        ExtendedGameOfLife energyFacade = new ExtendedGameOfLife();

        // Place a glider at top-left: cells at (1,0),(2,1),(0,2),(1,2),(2,2) and cross
        // next to it
        List<Coord> coords = List.of(
                new Coord(1, 0),
                new Coord(2, 1),
                new Coord(0, 2),
                new Coord(1, 2),
                new Coord(4, 4),
                new Coord(6, 4),
                new Coord(4, 6),
                new Coord(6, 6),
                new Coord(5, 5),
                new Coord(2, 2));

        Generation.createInitial(energyGame, energyGame.getBoard(), coords);

        // place an interactable tile
        Board.setInteractableTile(energyGame.getBoard(), new Coord(2, 2), 4);

        Game afterN = energyFacade.run(energyGame, 10);
        List<Generation> generations = afterN.getGenerations();

        Map<Integer, List<Cell>> gen0res = energyGame.getBoard().getCellsByEnergyLevel(generations.get(0));
        Map<Integer, List<Cell>> gen6res = energyGame.getBoard().getCellsByEnergyLevel(generations.get(6));
        Map<Integer, List<Cell>> gen10res = energyGame.getBoard().getCellsByEnergyLevel(generations.get(10));

        assertEquals("Wrong number of cells in gen0, key 0", 10, gen0res.get(0).size());

        assertEquals("Wrong number of cells in gen6, key 0", 3, gen6res.get(0).size());
        assertEquals("Wrong number of cells in gen6, key 1", 1, gen6res.get(1).size());
        assertEquals("Wrong number of cells in gen6, key 3", 1, gen6res.get(3).size());
        assertEquals("Wrong number of cells in gen6, key 5", 2, gen6res.get(5).size());

        assertEquals("Wrong number of cells in gen10, key 0", 2, gen10res.get(0).size());
        assertEquals("Wrong number of cells in gen10, key 1", 2, gen10res.get(1).size());
        assertEquals("Wrong number of cells in gen10, key 2", 1, gen10res.get(2).size());
        assertEquals("Wrong number of cells in gen10, key 4", 1, gen10res.get(4).size());
    }

    @Test
    public void testTopEnergyCellsSpecificGen() {
        assumeBranch("R2");
        Game energyGame = Game.create("CountGame", 10, 10);
        ExtendedGameOfLife energyFacade = new ExtendedGameOfLife();

        // Place a glider at top-left: cells at (1,0),(2,1),(0,2),(1,2),(2,2) and cross
        // next to it
        List<Coord> coords = List.of(
                new Coord(1, 0),
                new Coord(2, 1),
                new Coord(0, 2),
                new Coord(1, 2),
                new Coord(4, 4),
                new Coord(6, 4),
                new Coord(4, 6),
                new Coord(6, 6),
                new Coord(5, 5),
                new Coord(2, 2));

        Generation.createInitial(energyGame, energyGame.getBoard(), coords);

        // place an interactable tile
        Board.setInteractableTile(energyGame.getBoard(), new Coord(2, 2), 4);

        Game afterN = energyFacade.run(energyGame, 10);
        List<Generation> generations = afterN.getGenerations();

        List<Cell> gen0res = energyGame.getBoard().topEnergyCells(generations.get(0), 10);
        List<Cell> gen6res = energyGame.getBoard().topEnergyCells(generations.get(6), 10);
        List<Cell> gen10res = energyGame.getBoard().topEnergyCells(generations.get(10), 10);

        
        assertTrue("Wrong cell at index 0 for gen0", gen0res.get(0).getCoordinates().equals(new Coord(1, 0)));

        assertTrue("wrong cell at index 0 for gen6", gen6res.get(0).getCoordinates().equals(new Coord(5, 6))
                || gen6res.get(0).getCoordinates().equals(new Coord(6, 5))); // no policy is specied when lifepoints
        assertTrue("Wrong cell at index 3 for gen6", gen6res.get(2).getCoordinates().equals(new Coord(3, 2)));
        // are equal and distance is equal

        assertTrue("Wrong cell at index 0 for gen10", gen10res.get(0).getCoordinates().equals(new Coord(4, 2)));
        assertTrue("Wrong cell at index 3 for gen10", gen10res.get(3).getCoordinates().equals(new Coord(4, 4)));
    }

    @Test
    public void testGroupByNeighborCountSpecificGen() {
        assumeBranch("R2");
        Game energyGame = Game.create("CountGame", 10, 10);
        ExtendedGameOfLife energyFacade = new ExtendedGameOfLife();

        // Place a glider at top-left: cells at (1,0),(2,1),(0,2),(1,2),(2,2) and cross
        // next to it
        List<Coord> coords = List.of(
                new Coord(1, 0),
                new Coord(2, 1),
                new Coord(0, 2),
                new Coord(1, 2),
                new Coord(4, 4),
                new Coord(6, 4),
                new Coord(4, 6),
                new Coord(6, 6),
                new Coord(5, 5),
                new Coord(2, 2),
                new Coord(9, 9));

        Generation.createInitial(energyGame, energyGame.getBoard(), coords);

        // place an interactable tile
        Board.setInteractableTile(energyGame.getBoard(), new Coord(2, 2), 4);

        Game afterN = energyFacade.run(energyGame, 10);
        List<Generation> generations = afterN.getGenerations();

        Map<Integer, List<Cell>> res0gen = energyGame.getBoard().groupByAliveNeighborCount(generations.get(0));
        Map<Integer, List<Cell>> res6gen = energyGame.getBoard().groupByAliveNeighborCount(generations.get(6));
        Map<Integer, List<Cell>> res10gen = energyGame.getBoard().groupByAliveNeighborCount(generations.get(10));

        assertEquals("Wrong number of neighbors with key 1 for gen 0", 6, res0gen.get(1).size());
        assertEquals("Wrong number of neighbors with key 3 for gen 0", 2, res0gen.get(3).size());

        assertEquals("Wrong number of neighbors with key 1 for gen 6", 6, res6gen.get(1).size());
        assertEquals("Wrong number of neighbors with key 2 for gen 6", 1, res6gen.get(2).size());

        assertEquals("Wrong number of neighbors with key 2 for gen 10", 6, res10gen.get(2).size());

    }

    @Test
    public void testEnegryStatisticsSpecificGen() {
        assumeBranch("R2");
        Game energyGame = Game.create("CountGame", 10, 10);
        ExtendedGameOfLife energyFacade = new ExtendedGameOfLife();

        // Place a glider at top-left: cells at (1,0),(2,1),(0,2),(1,2),(2,2) and cross
        // next to it
        List<Coord> coords = List.of(
                new Coord(1, 0),
                new Coord(2, 1),
                new Coord(0, 2),
                new Coord(1, 2),
                new Coord(4, 4),
                new Coord(6, 4),
                new Coord(4, 6),
                new Coord(6, 6),
                new Coord(5, 5),
                new Coord(2, 2));

        Generation.createInitial(energyGame, energyGame.getBoard(), coords);

        // place an interactable tile
        Board.setInteractableTile(energyGame.getBoard(), new Coord(2, 2), 4);

        Game afterN = energyFacade.run(energyGame, 10);
        List<Generation> generations = afterN.getGenerations();

        IntSummaryStatistics res0gen = energyGame.getBoard().energyStatistics(generations.get(0));
        IntSummaryStatistics res6gen = energyGame.getBoard().energyStatistics(generations.get(6));
        IntSummaryStatistics res10gen = energyGame.getBoard().energyStatistics(generations.get(10));

        assertEquals("Wrong count for gen 0", 10, res0gen.getCount());
        assertEquals("Wrong sum for gen 0", 0, res0gen.getSum());
        assertEquals("Wrong avg for gen 0", 0, res0gen.getAverage(), 0.01);
        assertEquals("Wrong max for gen 0", 0, res0gen.getMax());
        assertEquals("Wrong min for gen 0", 0, res0gen.getMin());

        assertEquals("Wrong count for gen 6", 7, res6gen.getCount());
        assertEquals("Wrong sum for gen 6", 14, res6gen.getSum());
        assertEquals("Wrong avg for gen 6", 2.0, res6gen.getAverage(), 0.01);
        assertEquals("Wrong max for gen 6", 5, res6gen.getMax());
        assertEquals("Wrong min for gen 6", 0, res6gen.getMin());

        assertEquals("Wrong count for gen 10", 6, res10gen.getCount());
        assertEquals("Wrong sum for gen 10", 8, res10gen.getSum());
        assertEquals("Wrong avg for gen 10", 1.33333, res10gen.getAverage(), 0.01);
        assertEquals("Wrong max for gen 10", 4, res10gen.getMax());
        assertEquals("Wrong min for gen 10", 0, res10gen.getMin());

    }

    @Test
    public void testTimeSeriesStatsSpecificGen() {
        assumeBranch("R2");
        Game energyGame = Game.create("CountGame", 10, 10);
        ExtendedGameOfLife energyFacade = new ExtendedGameOfLife();

        // Place a glider at top-left: cells at (1,0),(2,1),(0,2),(1,2),(2,2) and cross
        // next to it
        List<Coord> coords = List.of(
                new Coord(1, 0),
                new Coord(2, 1),
                new Coord(0, 2),
                new Coord(1, 2),
                new Coord(4, 4),
                new Coord(6, 4),
                new Coord(4, 6),
                new Coord(6, 6),
                new Coord(5, 5),
                new Coord(2, 2));

        Generation.createInitial(energyGame, energyGame.getBoard(), coords);

        // place an interactable tile
        Board.setInteractableTile(energyGame.getBoard(), new Coord(2, 2), 4);

        Game afterN = energyFacade.run(energyGame, 10);
        List<Generation> generations = afterN.getGenerations();

        Map<Integer, IntSummaryStatistics> res = energyGame.getBoard().getTimeSeriesStats(2, 8);

        assertEquals("Wrong number of results got.", 7, res.keySet().size());
        assertNull("This entry should have been filtered!", res.get(9));
        assertNull("This entry should have been filtered", res.get(1));

        assertEquals("Wrong entry for gen 2", energyGame.getBoard().energyStatistics(generations.get(2)).getCount(),
                res.get(2).getCount());
        assertEquals("Wrong entry for gen 2", energyGame.getBoard().energyStatistics(generations.get(2)).getSum(),
                res.get(2).getSum());
        assertEquals("Wrong entry for gen 2", energyGame.getBoard().energyStatistics(generations.get(2)).getAverage(),
                res.get(2).getAverage(), 0.01);
        assertEquals("Wrong entry for gen 2", energyGame.getBoard().energyStatistics(generations.get(2)).getMax(),
                res.get(2).getMax());
        assertEquals("Wrong entry for gen 2", energyGame.getBoard().energyStatistics(generations.get(2)).getMin(),
                res.get(2).getMin());

        assertEquals("Wrong entry for gen 5", energyGame.getBoard().energyStatistics(generations.get(5)).getCount(),
                res.get(5).getCount());
        assertEquals("Wrong entry for gen 5", energyGame.getBoard().energyStatistics(generations.get(5)).getSum(),
                res.get(5).getSum());
        assertEquals("Wrong entry for gen 5", energyGame.getBoard().energyStatistics(generations.get(5)).getAverage(),
                res.get(5).getAverage(), 0.01);
        assertEquals("Wrong entry for gen 5", energyGame.getBoard().energyStatistics(generations.get(5)).getMax(),
                res.get(5).getMax());
        assertEquals("Wrong entry for gen 5", energyGame.getBoard().energyStatistics(generations.get(5)).getMin(),
                res.get(5).getMin());

        assertEquals("Wrong entry for gen 8", energyGame.getBoard().energyStatistics(generations.get(8)).getCount(),
                res.get(8).getCount());
        assertEquals("Wrong entry for gen 8", energyGame.getBoard().energyStatistics(generations.get(8)).getSum(),
                res.get(8).getSum());
        assertEquals("Wrong entry for gen 8", energyGame.getBoard().energyStatistics(generations.get(8)).getAverage(),
                res.get(8).getAverage(), 0.01);
        assertEquals("Wrong entry for gen 8", energyGame.getBoard().energyStatistics(generations.get(8)).getMax(),
                res.get(8).getMax());
        assertEquals("Wrong entry for gen 8", energyGame.getBoard().energyStatistics(generations.get(8)).getMin(),
                res.get(8).getMin());

    }

}
