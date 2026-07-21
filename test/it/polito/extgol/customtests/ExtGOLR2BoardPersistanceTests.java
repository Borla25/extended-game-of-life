package it.polito.extgol.customtests;

import java.util.Comparator;
import java.util.List;

import org.junit.AfterClass;
import static org.junit.Assert.assertEquals;
import org.junit.Before;
import org.junit.Test;

import it.polito.extgol.Board;
import it.polito.extgol.BoardRepository;
import it.polito.extgol.Coord;
import it.polito.extgol.ExtendedGameOfLife;
import it.polito.extgol.Game;
import it.polito.extgol.Generation;
import it.polito.extgol.JPAUtil;
import it.polito.extgol.Tile;
import static it.polito.extgol.test.TestBranchUtils.assumeBranch;
import it.polito.extgol.test.TestDatabaseUtil;

public class ExtGOLR2BoardPersistanceTests {

    /**
     * Set up a fresh database and game before each test.
     */
    @Before
    public void setUp() {
        TestDatabaseUtil.clearDatabase();
    }

    /**
     * Close JPA resources after all tests.
     */
    @AfterClass
    public static void closeDB() {
        JPAUtil.close();
    }

    @Test
    public void testDataPersisted() {
        assumeBranch("R2");
        BoardRepository boardRepository = new BoardRepository();
        Game energyGame = Game.create("persistGameTest", 10, 10);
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

        Board boardGen0 = afterN.getGenerations().get(0).getBoard();
        Board boardGen6 = afterN.getGenerations().get(6).getBoard();
        Board boardGen10 = afterN.getGenerations().get(10).getBoard();

        energyFacade.saveGame(energyGame);

        Board retrievedBoardGen0 = boardRepository.load((long) boardGen0.getId());
        Board retrievedBoardGen6 = boardRepository.load((long) boardGen6.getId());
        Board retrievedBoardGen10 = boardRepository.load((long) boardGen10.getId());

        Tile original, retrieved;
        for (int i = 0; i < boardGen0.getTiles().size(); i++) {
            original = boardGen0.getTiles().stream()
                    .sorted(Comparator.comparing(Tile::getX).thenComparing(Tile::getY))
                    .toList()
                    .get(i);
            retrieved = retrievedBoardGen0.getTiles().stream()
                    .sorted(Comparator.comparing(Tile::getX).thenComparing(Tile::getY))
                    .toList()
                    .get(i);

            assertEquals("Wrong gen0 X", original.getX(), retrieved.getX());
            assertEquals("Wrong gen0 Y", original.getY(), retrieved.getY());
            assertEquals("Wrong gen0 cell", original.getCell().getLifePoints(), retrieved.getCell().getLifePoints());
        }
        for (int i = 0; i < boardGen6.getTiles().size(); i++) {
            original = boardGen6.getTiles().stream()
                    .sorted(Comparator.comparing(Tile::getX).thenComparing(Tile::getY))
                    .toList()
                    .get(i);

            retrieved = retrievedBoardGen6.getTiles().stream()
                    .sorted(Comparator.comparing(Tile::getX).thenComparing(Tile::getY))
                    .toList()
                    .get(i);

            assertEquals("Wrong gen6 X", original.getX(), retrieved.getX());
            assertEquals("Wrong gen6 Y", original.getY(), retrieved.getY());
            assertEquals("Wrong gen6 cell", original.getCell().getLifePoints(), retrieved.getCell().getLifePoints());
        }
        for (int i = 0; i < boardGen10.getTiles().size(); i++) {
            original = boardGen10.getTiles().stream()
                    .sorted(Comparator.comparing(Tile::getX).thenComparing(Tile::getY))
                    .toList()
                    .get(i);
            retrieved = retrievedBoardGen10.getTiles().stream()
                    .sorted(Comparator.comparing(Tile::getX).thenComparing(Tile::getY))
                    .toList()
                    .get(i);

            assertEquals("Wrong gen10 X", original.getX(), retrieved.getX());
            assertEquals("Wrong gen10 Y", original.getY(), retrieved.getY());
            assertEquals("Wrong gen10 cell", original.getCell().getLifePoints(), retrieved.getCell().getLifePoints());
        }
    }

}
