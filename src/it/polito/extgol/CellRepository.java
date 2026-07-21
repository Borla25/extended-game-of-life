package it.polito.extgol;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

/**
 * Repository for Cell entity persistence operations.
 * Extends the generic repository with Cell-specific functionality.
 */
public class CellRepository extends GenericExtGOLRepository<Cell, Long> {

    /**
     * Constructs a new repository for Cell entities.
     */
    public CellRepository() {
        super(Cell.class);
    }

    /**
     * Loads a Cell entity by its ID with all relationships initialized.
     *
     * @param cellId the primary key of the cell to load
     * @return the loaded cell entity
     * @throws ExtendedGameOfLifeException if no cell exists with the given ID
     */
    public Cell load(Long cellId) throws ExtendedGameOfLifeException {
        if (cellId == null) {
            throw new ExtendedGameOfLifeException("Cell ID cannot be null");
        }

        EntityManager em = JPAUtil.getEntityManager();

        try {
            Cell cell = em.createQuery(
                    "SELECT c FROM Cell" +
                            "LEFT JOIN FETCH c.tile" +
                            "WHERE c.id = :cellId",
                    Cell.class)
                    .setParameter("cellId", cellId)
                    .getSingleResult();

            return cell;

        } catch (NoResultException e) {
            return null;

        } finally {
            em.close();
        }

    }
}
