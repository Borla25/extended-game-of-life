package it.polito.extgol.customtests;

import java.util.List;

import org.junit.AfterClass;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Before;
import org.junit.Test;

import it.polito.extgol.Board;
import it.polito.extgol.Cell;
import it.polito.extgol.Coord;
import it.polito.extgol.EventType;
import it.polito.extgol.ExtendedGameOfLife;
import it.polito.extgol.Game;
import it.polito.extgol.GameRepository;
import it.polito.extgol.Generation;
import it.polito.extgol.JPAUtil;
import static it.polito.extgol.test.TestBranchUtils.assumeBranch;
import it.polito.extgol.test.TestDatabaseUtil;

public class ExtGOLR3ExtendedCustomTests {

    private ExtendedGameOfLife facade;
    private Game game;
    private Board board;

    @AfterClass
    public static void tearDown() {
        JPAUtil.close();
    }

    @Before
    public void setup() {
        TestDatabaseUtil.clearDatabase();
        facade = new ExtendedGameOfLife();
        game = Game.createExtended("PersistenceTestGame", 5, 5);
        board = game.getBoard();
    }

    // ---- CORE RULES ----

    @Test
    public void testDeathDecreasesLifePoints() {
        assumeBranch("R3");
        Generation.createInitial(game, board, List.of(new Coord(1,1)));
        Cell cell = board.getTile(new Coord(1,1)).getCell();
        cell.setLifePoints(3);
        game.getGenerations().get(0).snapCells();

        facade.run(game, 1);
        assertEquals(2, cell.getLifePoints());  // -1 for death
    }

    @Test
    public void testSurvivalIncreasesLifePoints() {
        assumeBranch("R3");
        Generation.createInitial(game, board, List.of(new Coord(1,1), new Coord(1,2), new Coord(2,1)));
        Cell cell = board.getTile(new Coord(1,1)).getCell();
        cell.setLifePoints(0);
        game.getGenerations().get(0).snapCells();

        Game result = facade.run(game, 1);
        assertEquals(1, cell.getLifePoints());
    }

    @Test
    public void testRebirthResetsLifePoints() {
        assumeBranch("R3");
        Generation.createInitial(game, board, List.of(
            new Coord(0,1), new Coord(1,0), new Coord(1,2)
        ));

        facade.run(game, 1);
        Cell newCell = board.getTile(new Coord(1,1)).getCell();
        assertTrue(newCell.isAlive());
        assertEquals(0, newCell.getLifePoints());  // reset
    }   

    // ---- EVENTS ----

    @Test
    public void testCataclysmResetsLifePointsToZero() {
        assumeBranch("R3");
        Generation.createInitial(game, board, List.of(new Coord(1,1)));
        Cell cell = board.getTile(new Coord(1,1)).getCell();
        cell.setLifePoints(5);
        game.getEventMapInternal().put(0, EventType.CATACLYSM);
        game.getGenerations().get(0).snapCells();

        facade.run(game, 1, game.getEventMapInternal());
        assertEquals(-1, cell.getLifePoints());  // 0 from CATACLYSM, -1 death
    }

    @Test
    public void testFamineSubtractsOne() {
        assumeBranch("R3");
        Generation.createInitial(game, board, List.of(new Coord(1,1)));
        Cell cell = board.getTile(new Coord(1,1)).getCell();
        cell.setLifePoints(5);
        game.getEventMapInternal().put(0, EventType.FAMINE);
        game.getGenerations().get(0).snapCells();

        facade.run(game, 1, game.getEventMapInternal());
        assertEquals(3, cell.getLifePoints()); // -1 FAMINE, -1 death
    }

    @Test
    public void testBloomAddsTwo() {
        assumeBranch("R3");
        Generation.createInitial(game, board, List.of(new Coord(1,1), new Coord(1,2), new Coord(2,1)));
        Cell cell = board.getTile(new Coord(1,1)).getCell();
        game.getEventMapInternal().put(0, EventType.BLOOM);
        game.getGenerations().get(0).snapCells();

        facade.run(game, 1, game.getEventMapInternal());
        assertEquals(3, cell.getLifePoints()); // +1 survival, +2 bloom
    }

  
    // ---- PERSISTENCE ----

    @Test
    public void testGamePersistenceIncludesGenerationsAndEvents() {
        assumeBranch("R3");
        GameRepository repo = new GameRepository();

        // Setup initial state
        Generation.createInitial(game, board, List.of(new Coord(0,0), new Coord(1,1)));
        board.getTile(new Coord(0,0)).getCell().setLifePoints(4);
        board.getTile(new Coord(1,1)).getCell().setLifePoints(5);
        game.getEventMapInternal().put(0, EventType.FAMINE);
        game.getGenerations().get(0).snapCells();

        // Run 2 generations
        facade.run(game, 2, game.getEventMapInternal());

        // Persist and reload
        new it.polito.extgol.ExtendedGameOfLife().saveGame(game);
        Game loaded = repo.load(game.getId());
        Board loadedBoard = loaded.getBoard();

        Integer boardId = game.getBoard().getId();

        assertEquals("Should retain 3 generations", 3, loaded.getGenerations().size());
        assertEquals(EventType.FAMINE, Game.loadEvents(game).get(0));

        // Tests also the facade loadEvents
        assertEquals(EventType.FAMINE, facade.loadEvents().get(0));


        assertEquals("Wrong board id", boardId, loadedBoard.getId());

        Cell loadedCell = loadedBoard.getTile(new Coord(0,0)).getCell();
        assertEquals(2, loadedCell.getLifePoints());  // FAMINE + death: 4 - 1 - 1
    }

}
