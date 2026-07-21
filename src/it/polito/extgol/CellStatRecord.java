package it.polito.extgol;

import java.util.Comparator;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Entity representing a snapshot of a GOL cell's properties
 */
@Entity
@Table(name = "cell_stat_record", uniqueConstraints = @UniqueConstraint(columnNames = { "cell_id", "generation_id" }))
public class CellStatRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cell_id", nullable = false)
    private Cell cell;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "generation_id", nullable = false)
    private Generation generation;

    /**
     * In-memory coordinates, persisted as two columns cell_x and cell_y.
     */
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "x", column = @Column(name = "cell_x", nullable = false)),
            @AttributeOverride(name = "y", column = @Column(name = "cell_y", nullable = false))
    })
    private Coord cellCoord;

    @Column(name = "is_alive", nullable = false)
    private Boolean isAlive = false;

    @Column(name = "was_bitten", nullable = false)
    private Boolean wasBitten = false;

    @Column(name = "cell_mood", nullable = false)
    @Enumerated(EnumType.STRING)
    private CellMood cellMood = CellMood.NAIVE;

    @Column(name = "cell_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private CellType cellType = CellType.BASIC;

    @Column(name = "lifepoints", nullable = false)
    private Integer lifePoints = 0;

    public CellStatRecord() {
    }

    /**
     * Static factory, creates a snapshot of the cell's data for the given
     * generation
     * 
     * @param cell the cell to capture the snapshot
     * @param gen  the specific generation
     * @return CellStatRecord the newly created CellStatRecord
     */
    public static CellStatRecord createFromCellAndGeneration(Cell cell, Generation gen) {
        CellStatRecord createdRecord = new CellStatRecord();

        // Setting references to gen and key
        createdRecord.setCell(cell);
        createdRecord.setGeneration(gen);

        // Capturing cell's parameters
        createdRecord.setIsAlive(cell.isAlive());
        createdRecord.setWasBitten(cell.wasBitten());
        createdRecord.setCellMood(cell.getMood());
        createdRecord.setCellType(cell.getType());
        createdRecord.setLifePoints(cell.getLifePoints());
        createdRecord.setCoord(cell.getCoordinates());

        return createdRecord;
    }

    public Long getId() {
        return id;
    }

    public Cell getCell() {
        return cell;
    }

    public Boolean getIsAlive() {
        return isAlive;
    }

    public Boolean getWasBitten() {
        return wasBitten;
    }

    public CellMood getCellMood() {
        return cellMood;
    }

    public CellType getCellType() {
        return cellType;
    }

    public Integer getLifePoints() {
        return lifePoints;
    }

    public Coord getCoord() {
        return cellCoord;
    }

    public Generation getGeneration() {
        return generation;
    }

    public int getX() {
        return this.cellCoord.getX();
    }

    public int getY() {
        return this.cellCoord.getY();
    }

    public void setCoord(Coord coord) {
        this.cellCoord = coord;
    }

    public void setCell(Cell cell) {
        this.cell = cell;
    }

    public void setIsAlive(Boolean isAlive) {
        this.isAlive = isAlive;
    }

    public void setWasBitten(Boolean wasBitten) {
        this.wasBitten = wasBitten;
    }

    public void setCellMood(CellMood cellMood) {
        this.cellMood = cellMood;
    }

    public void setCellType(CellType cellType) {
        this.cellType = cellType;
    }

    public void setLifePoints(Integer lifePoints) {
        this.lifePoints = lifePoints;
    }

    public void setGeneration(Generation generation) {
        this.generation = generation;
    }

    /**
     * Calculates the distance of this cell from the top left corner
     * 
     * @return the distance from the top left corner as an int value
     */
    public int getDistFromTopLeft() {
        return cellCoord.getX() + cellCoord.getY();
    }

    /**
     * Compares two instances of CellStatRecord based on the number of lifepoints
     * 
     * @return a Comparator implementing the comparison
     */
    public static Comparator<CellStatRecord> compareByLifepoints() {
        return Comparator.comparing(CellStatRecord::getLifePoints);
    }

    /**
     * Compares two instances of CellStatRecord, comparing the row first and then the
     * column
     * 
     * @return a Comparator implementing the comparison
     */
    public static Comparator<CellStatRecord> compareByRowAndCol() {
        return Comparator.comparing(CellStatRecord::getX)
                .thenComparing(CellStatRecord::getY);
    }

    /**
     * Compares two instances of CellStatRecord based on the distance to the top left
     * corner
     * 
     * @return a Comparator implementing the comparison
     */
    public static Comparator<CellStatRecord> compareCloserToTopLeft() {
        return Comparator.comparingInt(CellStatRecord::getDistFromTopLeft).reversed();
    }

    

}
