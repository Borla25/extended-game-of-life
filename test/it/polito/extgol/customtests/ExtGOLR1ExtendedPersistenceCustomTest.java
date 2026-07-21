package it.polito.extgol.customtests;

import java.util.List;
import java.util.Optional;

import org.junit.AfterClass;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;
import org.junit.Before;
import org.junit.Test;

import it.polito.extgol.Board;
import it.polito.extgol.Cell;
import it.polito.extgol.CellMood;
import it.polito.extgol.CellRepository;
import it.polito.extgol.Coord;
import it.polito.extgol.Game;
import it.polito.extgol.Generation;
import it.polito.extgol.JPAUtil;
import it.polito.extgol.test.TestDatabaseUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class ExtGOLR1ExtendedPersistenceCustomTest {

    private static final String BRANCH = "R1";
    private CellRepository cellRepository;

    @AfterClass
    public static void tearDown() {
        JPAUtil.close();
    }

    @Before
    public void setup() {
        TestDatabaseUtil.clearDatabase();
        cellRepository = new CellRepository();
    }

    private void assumeBranch(String branch) {
        assumeTrue("Test only runs on branch " + branch, BRANCH.equals(branch));
    }

    /**
     * Helper method to create and persist a game context, then return the cell
     */
    private Cell setupPersistedCell(String gameName, Coord cellCoord, CellMood mood, int lifePoints, boolean isAlive) {
        String uniqueGameName = gameName + "_" + System.currentTimeMillis();
        Game game = Game.createExtended(uniqueGameName, 5, 5);
        Board board = game.getBoard();
        Generation.createInitial(game, board, List.of(cellCoord));

        Cell cell = board.getTile(cellCoord).getCell();
        cell.setAlive(isAlive);
        cell.setMood(mood);
        cell.setLifePoints(lifePoints);

        // Persist the entire game context (which cascades to board and cells)
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        try {
            em.persist(game);
            em.flush();
            tx.commit();
        } catch (Exception e) {
            tx.rollback();
            throw new RuntimeException("Failed to persist game context: " + e.getMessage(), e);
        } finally {
            em.close();
        }

        return cell;
    }


    @Test
    public void testR1GenericRepositoryFindById() {
        assumeBranch("R1");

        // Use helper to create pre-persisted cell
        Cell cell = setupPersistedCell("TestGame", new Coord(1, 1), CellMood.HEALER, 7, true);
        Long cellId = (Long) cell.getId();

        // Test findById from GenericExtGOLRepository
        Optional<Cell> found = cellRepository.findById(cellId);

        assertTrue("Cell should be found by ID", found.isPresent());
        assertEquals("Cell ID should match", cellId, found.get().getId());
        assertEquals("Cell mood should be preserved", CellMood.HEALER, found.get().getMood());
        assertEquals("Cell life points should be preserved", 7, found.get().getLifePoints());
    }

    @Test
    public void testR1GenericRepositoryFindAll() {
        assumeBranch("R1");

        // Create multiple pre-persisted cells
        Cell cell1 = setupPersistedCell("TestGame1", new Coord(1, 1), CellMood.VAMPIRE, 3, true);
        Cell cell2 = setupPersistedCell("TestGame2", new Coord(1, 1), CellMood.HEALER, 5, true);
        Cell cell3 = setupPersistedCell("TestGame3", new Coord(1, 1), CellMood.NAIVE, 1, true);

        // Test findAll from GenericExtGOLRepository
        List<Cell> allCells = cellRepository.findAll();

        assertTrue("Should find at least 3 cells", allCells.size() >= 3);

        // Verify all our cells are in the result
        boolean foundVampire = allCells.stream().anyMatch(c -> c.getMood() == CellMood.VAMPIRE);
        boolean foundHealer = allCells.stream().anyMatch(c -> c.getMood() == CellMood.HEALER);
        boolean foundNaive = allCells.stream().anyMatch(c -> c.getMood() == CellMood.NAIVE);

        assertTrue("Should find vampire cell", foundVampire);
        assertTrue("Should find healer cell", foundHealer);
        assertTrue("Should find naive cell", foundNaive);
    }

    @Test
    public void testR1GenericRepositoryUpdate() {
        assumeBranch("R1");

        // Create pre-persisted cell
        Cell cell = setupPersistedCell("TestGame", new Coord(1, 1), CellMood.NAIVE, 1, false);
        Long cellId = (Long) cell.getId();

        // Modify the cell
        cell.setAlive(true);
        cell.setMood(CellMood.HEALER);
        cell.setLifePoints(10);

        // Test update method from GenericExtGOLRepository
        cellRepository.update(cell);

        // Verify updates were persisted
        Optional<Cell> updated = cellRepository.findById(cellId);
        assertTrue("Cell should still exist after update", updated.isPresent());
        assertTrue("Cell should be alive after update", updated.get().isAlive());
        assertEquals("Mood should be updated", CellMood.HEALER, updated.get().getMood());
        assertEquals("Life points should be updated", 10, updated.get().getLifePoints());
    }
}
