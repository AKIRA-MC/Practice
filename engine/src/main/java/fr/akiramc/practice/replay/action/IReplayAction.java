package fr.akiramc.practice.replay.action;

import fr.akiramc.practice.replay.MatchReplay;

public interface IReplayAction {
    void tick(MatchReplay replay);

    void undo(MatchReplay replay);
}
