package it.polito.extgol;
import java.util.Map;


import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

/**
 * Repository class for managing persistence operations related to {@link Game}
 * entities.
 *
 * This class extends the generic {@link GenericExtGOLRepository} to provide
 * specialized access and utility methods for working with the Game aggregate.
 * In particular, it enables loading of Game instances with related lazy-loaded
 * data structures like Boards, Generations, and Event mappings.
 *
 * It supports:
 * <ul>
 * <li>Standard CRUD operations via inheritance from the generic
 * repository.</li>
 * <li>Loading complete game state with associated entities eagerly
 * fetched.</li>
 * <li>Extracting the schedule of {@link EventType} mapped to generations.</li>
 * </ul>
 *
 * All operations use JPA under the hood and provide defensive checks
 * to prevent invalid operations or missing data access.
 */
public class GameRepository extends GenericExtGOLRepository<Game, Long> {
    public GameRepository() {
        super(Game.class);
    }

    /**
     * Loads a {@link Game} entity from the database using its ID.
     *
     * @param gameId the unique identifier of the game to be loaded
     * @return the {@link Game} entity if found
     * @throws IllegalArgumentException if the provided gameId is null
     * @throws IllegalStateException    if no Game with the specified ID exists in
     *                                  the database
     */
    public Game load(Long gameId) {
        // used IllegalExceptions and not ExtendedGameOfLideExceptions to mantain
        // coherence
        if (gameId == null) {
            throw new IllegalArgumentException("Game ID cannot be null");
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {
            Game game = em.createQuery(
                    "SELECT g FROM Game g " +
                            "LEFT JOIN FETCH g.board b " +
                            "LEFT JOIN FETCH b.tiles t " +
                            "LEFT JOIN FETCH t.cell " +
                            "LEFT JOIN FETCH g.generations gen " +
                            "WHERE g.id = :gameId",
                    Game.class)
                    .setParameter("gameId", gameId)
                    .getSingleResult();

            return game;

        } catch (NoResultException e) {
            return null;
        }

        finally{
            em.close();
        }
    }

    /**
     * Loads the persisted event schedule for the given Game instance.
     * Delegates to the repository classes implementing
     * GenericExtGOLRepository to fetch the map of events
     * from the database, then returns it as an immutable map.
     *
     * @param game the detached Game instance whose events should be reloaded
     * @return an immutable Map from generation step to EventType
     * @throws IllegalArgumentException if the provided gameId is null
     * @throws IllegalStateException    if no Game with the specified ID exists in
     *                                  the database
     */
    public Map<Integer, EventType> loadEvents(Long gameId) {
        if (gameId == null) {
            throw new IllegalArgumentException("gameId must be non-null value.");
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {
            Game persistedGame = em.find(Game.class, gameId);

            if (persistedGame == null) {
                throw new IllegalStateException("Game with ID " + gameId + " not found in the database.");
            }

            Map<Integer, EventType> events = persistedGame.getEventMapInternal();
            return (events != null) ? Map.copyOf(events) : Map.of();

        } finally {
            em.close();
        }
    }
}
