package it.polito.extgol;

import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

public class BoardRepository extends GenericExtGOLRepository<Board, Long> {
    public BoardRepository() {
        super(Board.class);
    }

    /**
     * Loads an istance of a board from the database. Forces loading of all
     * referenced persisted objects to avoid issues due to LAZY retrieval policy
     *
     * @param boardId the board's id to look for in the database
     * @return A fully istanciated Optional<Board>
     */
    public Board load(Long boardId) {
        if (boardId == null)
            throw new IllegalArgumentException("boardId cannot be null!");

        EntityManager em = JPAUtil.getEntityManager();

        try {

            Board board = em.createQuery(
                    "SELECT b FROM Board b " +
                            "LEFT JOIN FETCH b.tiles t " +
                            "LEFT JOIN FETCH t.cell " +
                            "WHERE b.id = :boardId",
                    Board.class)
                    .setParameter("boardId", boardId)
                    .getSingleResult();

            return board;

        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }

    }
}
