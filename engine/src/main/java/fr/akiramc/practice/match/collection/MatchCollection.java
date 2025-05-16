package fr.akiramc.practice.match.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import com.mongodb.client.result.UpdateResult;
import fr.akiramc.practice.PracticeEngine;
import fr.akiramc.practice.arena.EngineArena;
import fr.akiramc.practice.arena.adapter.ReducedArenaTypeAdapter;
import fr.akiramc.practice.kit.EngineKit;
import fr.akiramc.practice.kit.Kit;
import fr.akiramc.practice.kit.adapter.ReducedKitTypeAdapter;
import fr.akiramc.practice.match.EngineMatch;
import fr.akiramc.practice.utils.typeadapters.ItemStackArrayTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.ItemStackTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.LocationTypeAdapter;
import fr.akiramc.practice.utils.typeadapters.PotionEffectTypeAdapter;
import fr.akiramc.shared.ClientAPI;
import fr.akiramc.shared.mongo.MongoCollection;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import kotlin.Pair;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.Nullable;
import java.util.List;
import java.util.UUID;

public class MatchCollection extends MongoCollection {
    private final PracticeEngine practiceEngine;

    private final Gson gson;

    public MatchCollection(PracticeEngine practiceEngine) {
        super("practice_matches", ClientAPI.getInstance().getMongoHandler());

        this.practiceEngine = practiceEngine;
        this.gson = new GsonBuilder()
                .registerTypeAdapter(Location.class, new LocationTypeAdapter())
                .registerTypeAdapter(PotionEffectType.class, new PotionEffectTypeAdapter())
                .registerTypeAdapter(ItemStack.class, new ItemStackTypeAdapter())
                .registerTypeAdapter(ItemStack[].class, new ItemStackArrayTypeAdapter())
                .registerTypeAdapter(EngineArena.class, new ReducedArenaTypeAdapter(practiceEngine.getArenaHandler()))
                .registerTypeAdapter(EngineKit.class, new ReducedKitTypeAdapter(practiceEngine.getKitHandler()))
                .create();
    }

    public Mono<EngineMatch> loadMatch(UUID id) {
        return Mono.from(collection.find(Filters.eq("_id", id.toString())).first())
                .map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), EngineMatch.class));
    }

    public Mono<Long> countMatches(Profile profile, @Nullable Kit kit, boolean ranked, @Nullable String playerSearch, PracticeSeason season) {
        String uniqueId = profile.getUniqueId().toString();
        Bson query = Filters.and(
                (season != null ? Filters.and(
                        Filters.gte("startTime", season.getStartDate()),
                        Filters.lte("startTime", season.getEndDate())
                ) : Filters.empty()),
                Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", uniqueId)),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", uniqueId))
                ),
                kit != null ? Filters.eq("kit.name", kit.getName(false)) : Filters.empty(),
                ranked ? Filters.eq("ranked", true) : Filters.empty(),
                playerSearch != null ? Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.regex("name", playerSearch, "i")),
                        Filters.elemMatch("teamB.matchPlayers", Filters.regex("name", playerSearch, "i"))
                ) : Filters.empty()
        );

        return Mono.from(collection.countDocuments(query));
    }

    public Flux<EngineMatch> findMatches(Profile profile, @Nullable Kit kit, boolean ranked, @Nullable String playerSearch, boolean reversed, int limit, int skip, PracticeSeason season) {
        String uniqueId = profile.getUniqueId().toString();
        Bson query = Filters.and(
                (season != null ? Filters.and(
                        Filters.gte("startTime", season.getStartDate()),
                        Filters.lte("startTime", season.getEndDate())
                ) : Filters.empty()),
                Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", uniqueId)),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", uniqueId))
                ),
                kit != null ? Filters.eq("kit.name", kit.getName(false)) : Filters.empty(),
                ranked ? Filters.eq("ranked", true) : Filters.empty(),
                playerSearch != null ? Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.regex("name", playerSearch, "i")),
                        Filters.elemMatch("teamB.matchPlayers", Filters.regex("name", playerSearch, "i"))
                ) : Filters.empty()
        );

        return Flux.from(collection.find(query).skip(skip).limit(limit).sort(reversed ? Filters.eq("startTime", -1) : Filters.eq("startTime", 1)))
                .map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), EngineMatch.class));
    }

    public Mono<Pair<Integer, Integer>> comparePlayers(UUID playerA, UUID playerB, @Nullable Kit kit, PracticeSeason season) {
        Bson query = Filters.and(
                (season != null ? Filters.and(
                        Filters.gte("startTime", season.getStartDate()),
                        Filters.lte("startTime", season.getEndDate())
                ) : Filters.empty()),
                Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", playerA.toString())),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", playerA.toString()))
                ),
                Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", playerB.toString())),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", playerB.toString()))
                ),
                kit != null ? Filters.eq("kit.name", kit.getName(false)) : Filters.empty(),
                Filters.eq("ranked", true)
        );

        return Flux.from(collection.find(query)).collectList().map(documents -> {
            int playerAWins = 0;
            int playerBWins = 0;

            for (Document doc : documents) {
                Document teamADoc = doc.get("teamA", Document.class);
                Document teamBDoc = doc.get("teamB", Document.class);

                List<Document> teamAPlayers = teamADoc.getList("matchPlayers", Document.class);
                List<Document> teamBPlayers = teamBDoc.getList("matchPlayers", Document.class);

                // Identify which team Player A is on
                boolean playerAInTeamA = teamAPlayers.stream().anyMatch(p -> p.getString("uniqueId").equals(playerA.toString()));
                boolean playerAInTeamB = !playerAInTeamA && teamBPlayers.stream().anyMatch(p -> p.getString("uniqueId").equals(playerA.toString()));

                // Identify which team Player B is on
                boolean playerBInTeamA = teamAPlayers.stream().anyMatch(p -> p.getString("uniqueId").equals(playerB.toString()));
                boolean playerBInTeamB = !playerBInTeamA && teamBPlayers.stream().anyMatch(p -> p.getString("uniqueId").equals(playerB.toString()));

                boolean playerADead = false;
                boolean playerBDead = false;

                // Determine playerA's isDead status
                if (playerAInTeamA) {
                    playerADead = teamAPlayers.getFirst().getBoolean("isDead");
                } else if (playerAInTeamB) {
                    playerADead = teamBPlayers.getFirst().getBoolean("isDead");
                }

                // Determine playerB's isDead status
                if (playerBInTeamA) {
                    playerBDead = teamAPlayers.getFirst().getBoolean("isDead");
                } else if (playerBInTeamB) {
                    playerBDead = teamBPlayers.getFirst().getBoolean("isDead");
                }

                // Determine who won
                if (playerADead && !playerBDead) {
                    playerBWins++;
                } else if (playerBDead && !playerADead) {
                    playerAWins++;
                }
                // If both are dead or both alive, no one gets a win increment for this match
            }

            return new Pair<>(playerAWins, playerBWins);
        });
    }

    public Mono<UpdateResult> saveMatch(EngineMatch match) {
        return Mono.from(collection.replaceOne(
                Filters.eq("_id", match.getUniqueId().toString()),
                Document.parse(gson.toJson(match)),
                new ReplaceOptions().upsert(true)));
    }

    @Override
    public <T> Flux<T> find(Class<T> clazz, Bson query) {
        return Flux.from(collection.find(query)).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }
}
