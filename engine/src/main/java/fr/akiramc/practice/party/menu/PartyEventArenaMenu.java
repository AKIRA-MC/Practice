package fr.akiramc.practice.party.menu;

import fr.akiramc.bukkit.menu.Menu;
import fr.akiramc.bukkit.util.chat.CC;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.Arena;
import fr.akiramc.practice.arena.ArenaPosition;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.EngineArenaPosition;
import fr.akiramc.practice.arena.menu.AbstractArenaMenu;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.match.EngineMatchPlayer;
import fr.akiramc.practice.match.EngineMatchTeam;
import fr.akiramc.practice.party.Party;
import fr.akiramc.practice.profile.PracticeProfile;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class PartyEventArenaMenu extends AbstractArenaMenu {
    private final boolean split;

    public PartyEventArenaMenu(PracticeEngine practiceEngine, Kit kit, Menu oldMenu, boolean split) {
        super(practiceEngine, kit, oldMenu);
        this.split = split;
    }

    @Override
    public boolean isValid(Arena arena) {
        return arena.getKits().contains(kit);
    }

    @Override
    public void onClick(PracticeProfile profile, Player player, Arena arena, int bestOf) {
        Party party = profile.getParty();
        List<PracticeProfile> validPlayers = party.getValidPlayers();
        if (validPlayers.size() < 2) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "party_event_not_enough_players", "§cIl faut au moins 2 joueurs dans votre groupe."));
            return;
        }

        boolean randomArena = arena == null;
        if (randomArena) {
            arena = practiceEngine.getArenaHandler().getRandomArena(kit);
        }

        ArenaPosition arenaPosition = arena.getFreePosition();
        if (arenaPosition == null) {
            player.sendMessage(CC.translateOrDefault(CC.AKIRA_PREFIX, player, "arena_no_positions_available", "§cIl n'y a plus de place dans cette arène."));
            return;
        }

        EngineMatch match = new EngineMatch(practiceEngine, (EngineKit) kit, (EngineArena) arena, (EngineArenaPosition)
                arenaPosition, false, !split);
        Collections.shuffle(validPlayers);

        EngineMatchTeam teamA = new EngineMatchTeam(practiceEngine, match);
        EngineMatchTeam teamB = new EngineMatchTeam(practiceEngine, match);

        if (split) {
            for (int i = 0; i < validPlayers.size(); i++) {
                PracticeProfile practiceProfile = validPlayers.get(i);
                if (practiceProfile.isSpectating()) {
                    practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
                }

                if (i % 2 == 0) {
                    EngineMatchPlayer matchPlayer = new EngineMatchPlayer(practiceEngine, match, teamA,
                            practiceProfile.getName(), practiceProfile.getUniqueId());
                    teamA.addMatchPlayer(matchPlayer);
                    if (teamA.getName() == null) {
                        teamA.setName(practiceProfile.getDisplayName());
                    }
                } else {
                    EngineMatchPlayer matchPlayer = new EngineMatchPlayer(practiceEngine, match, teamB,
                            practiceProfile.getName(), practiceProfile.getUniqueId());
                    teamB.addMatchPlayer(matchPlayer);
                    if (teamB.getName() == null) {
                        teamB.setName(practiceProfile.getDisplayName());
                    }
                }
            }
        } else {
            teamA.setName("FFAA");
            teamB.setName("FFAB");

            for (PracticeProfile practiceProfile : validPlayers) {
                if (practiceProfile.isSpectating()) {
                    practiceProfile.getSpectatingMatch().removeSpectator(practiceProfile, false);
                }

                EngineMatchPlayer matchPlayer = new EngineMatchPlayer(practiceEngine, match, teamA,
                        practiceProfile.getName(), practiceProfile.getUniqueId());
                teamA.addMatchPlayer(matchPlayer);
            }
        }

        match.setTeamA(teamA);
        match.setTeamB(teamB);
        match.createStartTask();
    }
}
