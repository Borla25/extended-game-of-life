package it.polito.extgol;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("HIGHLANDER")
public class HighlanderCell extends Cell {
    @Column(name = "resistance")
    private int resistance = 3;

    public HighlanderCell() {
        super();
        this.cellType = CellType.HIGHLANDER;
    }

    public HighlanderCell(Coord tileCoord) {
        super(tileCoord);
        this.cellType = CellType.HIGHLANDER;
    }

    public HighlanderCell(Coord tileCoord, Tile t, Board b, Game g) {
        super(tileCoord, t, b, g);
        this.cellType = CellType.HIGHLANDER;
    }

    @Override
    protected boolean applySpecialAbilities(int aliveNeighbors, boolean wasAlive, boolean willLive) {
        // Highlander resurrection ability
        if (wasAlive && !willLive && resistance > 0) {
            resistance--;
            this.lifepoints++;
            return true;
        }

        // Reset resistance if cell comes back to life naturally
        if (!wasAlive && willLive) {
            resistance = 3;
        }

        return willLive;
    }
}