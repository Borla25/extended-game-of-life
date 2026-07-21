package it.polito.extgol;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("SOCIAL")
public class SocialCell extends Cell {
    public SocialCell() {
        this.cellType = CellType.SOCIAL;
    }

    public SocialCell(Coord tileCoord) {
        super(tileCoord);
        this.cellType = CellType.SOCIAL;
    }

    public SocialCell(Coord tileCoord, Tile t, Board b, Game g) {
        super(tileCoord, t, b, g);
        this.cellType = CellType.SOCIAL;
    }

    @Override
    protected boolean applyEvolutionRules(int aliveNeighbors, boolean currentlyAlive) {
        boolean willLive = currentlyAlive;

        if (currentlyAlive) {
            if (aliveNeighbors < 2) {
                willLive = false;
                this.lifepoints = Math.max(0, this.lifepoints - 1);
            } else {
                // Social cells never die from overpopulation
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