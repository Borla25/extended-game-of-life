package it.polito.extgol.customtests;

import java.util.List;
import java.util.Map;

import org.junit.AfterClass;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;
import org.junit.Before;
import org.junit.Test;

import it.polito.extgol.Board;
import it.polito.extgol.Cell;
import it.polito.extgol.CellMood;
import it.polito.extgol.CellType;
import it.polito.extgol.Coord;
import it.polito.extgol.ExtendedGameOfLife;
import it.polito.extgol.Game;
import it.polito.extgol.Generation;
import it.polito.extgol.Tile;

public class ExtGOLR1ExtendedCustomTest {

    private static final String BRANCH = "R1";
    private ExtendedGameOfLife facade;
    private Game game;
    private Board board;

    @Before
    public void setUp() {
        this.facade = new ExtendedGameOfLife();
        this.game = Game.createExtended("TestGame", 5, 5);
        this.board = game.getBoard();
    }

    @AfterClass
    public static void tearDown() {
        // Clean up resources if needed
    }

    private void assumeBranch(String branch) {
        assumeTrue("Test only runs on branch " + branch, BRANCH.equals(branch));
    }

    @Test
    public void testR1VampireCannotBiteNegativeLifePoints() {
        assumeBranch("R1");

        Cell vampire = new Cell();
        vampire.setAlive(true);
        vampire.setMood(CellMood.VAMPIRE);
        vampire.setLifePoints(2);

        Cell naive = new Cell();
        naive.setAlive(true);
        naive.setMood(CellMood.NAIVE);
        naive.setLifePoints(-1);

        vampire.interact(naive);

        assertEquals("Vampire should not be able to bite cell with negative lifePoints",
                2, vampire.getLifePoints());
        assertEquals("Naive cell should keep negative lifePoints",
                -1, naive.getLifePoints());
        assertEquals("Naive cell should not become vampire",
                CellMood.NAIVE, naive.getMood());
    }

    @Test
    public void testR1VampireCanBiteZeroLifePoints() {
        assumeBranch("R1");

        Cell vampire = new Cell();
        vampire.setAlive(true);
        vampire.setMood(CellMood.VAMPIRE);
        vampire.setLifePoints(1);

        Cell naive = new Cell();
        naive.setAlive(true);
        naive.setMood(CellMood.NAIVE);
        naive.setLifePoints(0);
        vampire.interact(naive);

        assertEquals("Vampire should gain 1 lifePoint from biting cell with 0 lifePoints",
                2, vampire.getLifePoints());
        assertEquals("Naive cell should lose 1 lifePoint",
                -1, naive.getLifePoints());
    }

    @Test
    public void testR1HealerCannotBeBittenWithNegativeLifePoints() {
        assumeBranch("R1");

        Cell vampire = new Cell();
        vampire.setAlive(true);
        vampire.setMood(CellMood.VAMPIRE);
        vampire.setLifePoints(2);

        Cell healer = new Cell();
        healer.setAlive(true);
        healer.setMood(CellMood.HEALER);
        healer.setLifePoints(-1);

        vampire.interact(healer);

        assertEquals("Vampire should not gain lifePoints from healer with negative lifePoints",
                2, vampire.getLifePoints());
        assertEquals("Healer should keep negative lifePoints",
                -1, healer.getLifePoints());
        assertEquals("Healer should remain healer",
                CellMood.HEALER, healer.getMood());
    }

    @Test
    public void testR1MoodTransformationHappensInEvolutionNotInteraction() {
        assumeBranch("R1");

        Cell vampire = new Cell();
        vampire.setAlive(true);
        vampire.setMood(CellMood.VAMPIRE);
        vampire.setLifePoints(1);

        Cell naive = new Cell();
        naive.setAlive(true);
        naive.setMood(CellMood.NAIVE);
        naive.setLifePoints(1);

        // Interaction phase - mood should NOT change yet
        vampire.interact(naive);

        assertEquals("Naive cell should still be NAIVE immediately after interaction",
                CellMood.NAIVE, naive.getMood());
        assertTrue("Naive cell should be marked as bitten", naive.wasBitten());

        // Evolution phase - mood should change here
        naive.evolve(2); // Assuming 2 neighbors for survival

        assertEquals("Naive cell should become VAMPIRE after evolution",
                CellMood.VAMPIRE, naive.getMood());
        assertFalse("Bitten status should be reset after evolution", naive.wasBitten());
    }

    @Test
    public void testR1MultipleVampiresOnSameTarget() {
        assumeBranch("R1");

        // Create scenario where multiple vampires can bite the same target
        List<Coord> coords = List.of(
                new Coord(0, 1), new Coord(1, 0),
                new Coord(1, 1), new Coord(1, 2));

        Generation init = Generation.createInitial(game, board, coords);

        // Make corner cells vampires, center cell naive
        game.setMoods(CellMood.VAMPIRE, List.of(new Coord(0, 1), new Coord(1, 0)));
        game.setMoods(CellMood.NAIVE, List.of(new Coord(1, 1)));

        Cell target = board.getTile(new Coord(1, 1)).getCell();
        target.setLifePoints(5); // Give it enough life points
        init.snapCells();

        Game result = facade.run(game, 1);

        Generation next = result.getGenerations().get(1);
        Map<Cell, Integer> energies = next.getEnergyStates();

        assertTrue("Target should lose multiple life points",
                energies.get(target) < 5);
    }

    @Test
    public void testR1VampireOutbreakSimplified() {
        assumeBranch("R1");

        // Create a simple 3x3 block pattern
        List<Coord> population = List.of(
                new Coord(1, 1), new Coord(1, 2), new Coord(1, 3),
                new Coord(2, 1), new Coord(2, 2), new Coord(2, 3),
                new Coord(3, 1), new Coord(3, 2), new Coord(3, 3));

        Generation init = Generation.createInitial(game, board, population);

        // Make center cell a vampire
        game.setMoods(CellMood.VAMPIRE, List.of(new Coord(2, 2)));

        for (Coord coord : population) {
            Cell cell = board.getTile(coord).getCell();
            cell.setLifePoints(2);
        }

        init.snapCells();

        Game result = facade.run(game, 2);

        // Just verify the system works and vampires can spread
        Generation gen2 = result.getGenerations().get(2);
        Map<Cell, CellMood> moods = gen2.getMoodStates();

        long vampireCount = moods.values().stream()
                .filter(mood -> mood == CellMood.VAMPIRE)
                .count();

        assertTrue("Should have at least one vampire after 2 generations", vampireCount >= 1);
    }

    @Test
    public void testR1EnergyConservation() {
        assumeBranch("R1");

        // Test that energy is conserved in interactions
        List<Coord> coords = List.of(
                new Coord(1, 1), new Coord(1, 2));

        Generation init = Generation.createInitial(game, board, coords);

        game.setMoods(CellMood.VAMPIRE, List.of(new Coord(1, 1)));
        game.setMoods(CellMood.NAIVE, List.of(new Coord(1, 2)));

        Cell vampire = board.getTile(new Coord(1, 1)).getCell();
        Cell naive = board.getTile(new Coord(1, 2)).getCell();

        vampire.setLifePoints(3);
        naive.setLifePoints(2);

        int totalEnergyBefore = vampire.getLifePoints() + naive.getLifePoints();
        init.snapCells();

        vampire.interact(naive);

        int totalEnergyAfter = vampire.getLifePoints() + naive.getLifePoints();

        assertEquals("Energy should be conserved in vampire-naive interaction",
                totalEnergyBefore, totalEnergyAfter);
    }

    @Test
    public void testR1VampireBiteTracking() {
        assumeBranch("R1");

        Cell vampire = new Cell();
        vampire.setAlive(true);
        vampire.setMood(CellMood.VAMPIRE);
        vampire.setLifePoints(1);

        Cell naive = new Cell();
        naive.setAlive(true);
        naive.setMood(CellMood.NAIVE);
        naive.setLifePoints(1);

        assertFalse("Naive should not be bitten initially", naive.wasBitten());

        vampire.interact(naive);

        assertTrue("Naive should be marked as bitten after vampire interaction",
                naive.wasBitten());
        assertEquals("Vampire should gain 1 life point", 2, vampire.getLifePoints());
        assertEquals("Naive should lose 1 life point", 0, naive.getLifePoints());

        // After evolution, bitten status should be reset
        naive.evolve(2);
        assertFalse("Bitten status should be reset after evolution", naive.wasBitten());
    }

    @Test
    public void testR1SetMoodsMethodWorks() {
        assumeBranch("R1");

        Generation init = Generation.createInitial(game, board,
                List.of(new Coord(1, 1), new Coord(2, 2)));

        // Test that setMoods actually changes cell moods
        Cell cell1 = board.getTile(new Coord(1, 1)).getCell();
        Cell cell2 = board.getTile(new Coord(2, 2)).getCell();

        assertEquals("Cell should start as NAIVE", CellMood.NAIVE, cell1.getMood());
        assertEquals("Cell should start as NAIVE", CellMood.NAIVE, cell2.getMood());

        game.setMoods(CellMood.VAMPIRE, List.of(new Coord(1, 1)));
        game.setMoods(CellMood.HEALER, List.of(new Coord(2, 2)));

        assertEquals("Cell should be VAMPIRE after setMoods", CellMood.VAMPIRE, cell1.getMood());
        assertEquals("Cell should be HEALER after setMoods", CellMood.HEALER, cell2.getMood());
    }

    @Test
    public void testR1ComplexEcosystemStability() {
        assumeBranch("R1");

        // Test mixed ecosystem with multiple cell types AND moods
        Game mixedGame = Game.createExtended("MixedTest", 6, 6);
        Map<Coord, CellType> cellTypes = Map.of(
                new Coord(2, 2), CellType.SOCIAL, // Vampire social
                new Coord(3, 3), CellType.HIGHLANDER, // Healer highlander
                new Coord(4, 4), CellType.LONER, // Naive loner
                new Coord(1, 1), CellType.BASIC // Basic vampire
        );

        Generation init = Generation.createInitial(mixedGame, mixedGame.getBoard(), cellTypes);

        mixedGame.setMoods(CellMood.VAMPIRE, List.of(new Coord(2, 2), new Coord(1, 1)));
        mixedGame.setMoods(CellMood.HEALER, List.of(new Coord(3, 3)));

        init.snapCells();
        Game result = facade.run(mixedGame, 5);

        // Test that cell types are preserved while moods can change
        Cell socialVampire = mixedGame.getBoard().getTile(new Coord(2, 2)).getCell();
        assertEquals("SOCIAL cell should keep its type", CellType.SOCIAL, socialVampire.getType());

        // Test that specialized evolution rules still work with moods
        Cell highlanderHealer = mixedGame.getBoard().getTile(new Coord(3, 3)).getCell();
        assertEquals("HIGHLANDER should keep type", CellType.HIGHLANDER, highlanderHealer.getType());
    }

    @Test
    public void testR1VampireCannotBiteDeadCells() {
        assumeBranch("R1");

        Cell vampire = new Cell();
        vampire.setAlive(true);
        vampire.setMood(CellMood.VAMPIRE);
        vampire.setLifePoints(2);

        Cell deadCell = new Cell();
        deadCell.setAlive(false);
        deadCell.setMood(CellMood.NAIVE);
        deadCell.setLifePoints(3);

        int initialVampireLP = vampire.getLifePoints();
        vampire.interact(deadCell);

        assertEquals("Vampire should not gain energy from dead cells",
                initialVampireLP, vampire.getLifePoints());
        assertEquals("Dead cell should not lose energy",
                3, deadCell.getLifePoints());
    }

    @Test
    public void testR1HealerOverhealingBehavior() {
        assumeBranch("R1");

        Cell healer = new Cell();
        healer.setAlive(true);
        healer.setMood(CellMood.HEALER);
        healer.setLifePoints(1);

        Cell naive = new Cell();
        naive.setAlive(true);
        naive.setMood(CellMood.NAIVE);
        naive.setLifePoints(10);

        healer.interact(naive);

        assertEquals("Healer should still heal high-LP cells", 11, naive.getLifePoints());
        assertEquals("Healer LP unchanged", 1, healer.getLifePoints());
    }

    @Test
    public void testR1TileInteractionWithMoods() {
        assumeBranch("R1");

        // Test how tile modifiers interact with vampire/healer behaviors
        List<Coord> coords = List.of(new Coord(2, 2));
        Generation init = Generation.createInitial(game, board, coords);

        Tile tile = board.getTile(new Coord(2, 2));
        tile.setLifePointModifier(-2);

        Cell vampire = tile.getCell();
        vampire.setMood(CellMood.VAMPIRE);
        vampire.setLifePoints(3);

        init.snapCells();
        Game result = facade.run(game, 1);

        // Verify tile effects interact properly with vampire evolution
        Generation next = result.getGenerations().get(1);
        Map<Cell, Integer> energies = next.getEnergyStates();

        assertTrue("Tile modifier should affect vampire energy",
                energies.get(vampire) != 3);
    }
}
