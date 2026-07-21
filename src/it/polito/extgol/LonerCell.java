package it.polito.extgol;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("LONER")
public class LonerCell extends Cell {
    public LonerCell() {
        this.cellType = CellType.LONER;
    }

    public LonerCell(Coord tileCoord) {
        super(tileCoord);
        this.cellType = CellType.LONER;
    }

    public LonerCell(Coord tileCoord, Tile t, Board b, Game g) {
        super(tileCoord, t, b, g);
        this.cellType = CellType.LONER;
    }

    @Override
    protected boolean applyEvolutionRules(int aliveNeighbors, boolean currentlyAlive) {
        boolean willLive = currentlyAlive;

        if (currentlyAlive) {
            // Loners can survive with just 1 neighbor
            if (aliveNeighbors < 1 || aliveNeighbors > 3) {
                willLive = false;
                this.lifepoints = Math.max(0, this.lifepoints - 1);
            } else {
                willLive = true;
                this.lifepoints++;
            }
        } else {
            // Birth rules same as base class
            if (aliveNeighbors == 3) {
                willLive = true;
                this.lifepoints = 0;
            }
        }

        return willLive;
    }

}
