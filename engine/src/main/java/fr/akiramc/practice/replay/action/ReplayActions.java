package fr.akiramc.practice.replay.action;

import fr.akiramc.practice.replay.action.list.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Getter
@RequiredArgsConstructor
public class ReplayActions {
    private List<PlayerInfoAction> playerInfoActions = new ArrayList<>();
    private List<PlayerSwingAction> playerSwingActions = new ArrayList<>();
    private List<PlayerDamageAction> playerDamageActions = new ArrayList<>();
    private List<PlayerInventoryAction> playerInventoryActions = new ArrayList<>();
    private List<PlayerProjectileAction> playerProjectileActions = new ArrayList<>();
    private List<BlockUpdateAction> blockUpdateActions = new ArrayList<>();
    private List<PlayerCustomAction> playerCustomActions = new ArrayList<>();

    public void destroy() {
        this.playerInfoActions.clear();
        this.playerSwingActions.clear();
        this.playerDamageActions.clear();
        this.playerInventoryActions.clear();
        this.playerProjectileActions.clear();
        this.blockUpdateActions.clear();
        this.playerCustomActions.clear();

        this.playerInfoActions = null;
        this.playerSwingActions = null;
        this.playerDamageActions = null;
        this.playerInventoryActions = null;
        this.playerProjectileActions = null;
        this.blockUpdateActions = null;
        this.playerCustomActions = null;
    }
}
