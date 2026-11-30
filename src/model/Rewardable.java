package model;

import exceptions.*;
import ui.*;
import data.*;

/**
 * Abstraction: describes WHAT a reward can do, not HOW it does it.
 * The player only calls these methods and never needs the details.
 */
public interface Rewardable {
    Rarity getRarity();
    int getBonusPoints();
    boolean isClaimed();
    int claimReward();
}
