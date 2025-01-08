package fr.akiramc.practice.replay.action;

import fr.akiramc.practice.replay.action.list.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class ReplayActions {
    private final List<PlayerInfoAction> playerInfoActions = new ArrayList<>();
    private final List<PlayerSwingAction> playerSwingActions = new ArrayList<>();
    private final List<PlayerDamageAction> playerDamageActions = new ArrayList<>();
    private final List<PlayerInventoryAction> playerInventoryActions = new ArrayList<>();
    private final List<PlayerProjectileAction> playerProjectileActions = new ArrayList<>();
    private final List<BlockUpdateAction> blockUpdateActions = new ArrayList<>();
    private final List<PlayerCustomAction> playerCustomActions = new ArrayList<>();
}
