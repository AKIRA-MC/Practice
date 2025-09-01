package fr.akiramc.practice.match.collection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mongodb.bulk.BulkWriteResult;
import com.mongodb.client.model.*;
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
import it.unimi.dsi.fastutil.Pair;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bukkit.Location;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.Nullable;
import java.util.ArrayList;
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

    public Mono<EngineMatch> loadMatch(String id) {
        return Mono.from(collection.find(Filters.eq("_id", id)).first())
                .map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), EngineMatch.class));
    }

    public Mono<Long> countMatches(Profile profile, @Nullable Kit kit, boolean ranked, @Nullable String playerSearch, PracticeSeason season) {
        String uniqueId = profile.getUniqueId().toString();
        Bson kitFilter;
        if (kit == null) {
            kitFilter = Filters.empty();
        } else if ("Random".equals(kit.getName())) {
            kitFilter = Filters.eq("randomKit", true);
        } else {
            kitFilter = Filters.eq("kit.name", kit.getName(false));
        }

        Bson query = Filters.and(
                season != null ? Filters.and(
                        Filters.gte("startTime", season.getStartDate()),
                        Filters.lte("startTime", season.getEndDate())
                ) : Filters.empty(),
                Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", uniqueId)),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", uniqueId))
                ),
                kitFilter,
                ranked ? Filters.eq("ranked", true) : Filters.empty(),
                playerSearch != null ? Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.regex("name", playerSearch, "i")),
                        Filters.elemMatch("teamB.matchPlayers", Filters.regex("name", playerSearch, "i"))
                ) : Filters.empty()
        );

        return Mono.from(collection.countDocuments(query));

    }

    public Flux<EngineMatch> findMatches(Profile profile, @Nullable Kit kit, boolean ranked,
                                         @Nullable String playerSearch, boolean reversed, int limit,
                                         int skip, PracticeSeason season) {
        String uniqueId = profile.getUniqueId().toString();

        // Filtre pour le kit
        Bson kitFilter;
        if (kit == null) {
            kitFilter = Filters.empty();
        } else if ("Random".equals(kit.getName())) {
            kitFilter = Filters.eq("randomKit", true);
        } else {
            kitFilter = Filters.eq("kit.name", kit.getName(false));
        }

        // Filtre principal
        Bson query = Filters.and(
                season != null ? Filters.and(
                        Filters.gte("startTime", season.getStartDate()),
                        Filters.lte("startTime", season.getEndDate())
                ) : Filters.empty(),
                Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", uniqueId)),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", uniqueId))
                ),
                kitFilter,
                ranked ? Filters.eq("ranked", true) : Filters.empty(),
                playerSearch != null ? Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.regex("name", playerSearch, "i")),
                        Filters.elemMatch("teamB.matchPlayers", Filters.regex("name", playerSearch, "i"))
                ) : Filters.empty()
        );

        // Tri correct avec Sorts
        Bson sort = reversed ? Sorts.descending("startTime") : Sorts.ascending("startTime");

        return Flux.from(collection.find(query)
                        .skip(skip)
                        .limit(limit)
                        .sort(sort))
                .map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), EngineMatch.class));
    }


    public Mono<Pair<Integer, Integer>> comparePlayers(UUID playerA, UUID playerB, @Nullable Kit kit, PracticeSeason season) {
        // Filtre kit
        Bson kitFilter;
        if (kit == null) {
            kitFilter = Filters.empty();
        } else if ("Random".equals(kit.getName())) {
            kitFilter = Filters.eq("randomKit", true);
        } else {
            kitFilter = Filters.eq("kit.name", kit.getName(false));
        }

        // Filtre commun pour les joueurs et la saison
        Bson query = Filters.and(
                season != null ? Filters.and(
                        Filters.gte("startTime", season.getStartDate()),
                        Filters.lte("startTime", season.getEndDate())
                ) : Filters.empty(),
                Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", playerA.toString())),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", playerA.toString()))
                ),
                // Si joueurs différents, ajoute filtre pour playerB
                playerA.equals(playerB) ? Filters.empty() : Filters.or(
                        Filters.elemMatch("teamA.matchPlayers", Filters.eq("uniqueId", playerB.toString())),
                        Filters.elemMatch("teamB.matchPlayers", Filters.eq("uniqueId", playerB.toString()))
                ),
                kitFilter,
                Filters.eq("ranked", true)
        );

        return Flux.from(collection.find(query))
                .collectList()
                .map(documents -> {
                    int playerAWins = 0;
                    int playerBWins = 0;

                    for (Document doc : documents) {
                        Document teamADoc = doc.get("teamA", Document.class);
                        Document teamBDoc = doc.get("teamB", Document.class);

                        List<Document> teamAPlayers = teamADoc.getList("matchPlayers", Document.class);
                        List<Document> teamBPlayers = teamBDoc.getList("matchPlayers", Document.class);

                        boolean playerAInTeamA = teamAPlayers.stream().anyMatch(p -> p.getString("uniqueId").equals(playerA.toString()));
                        boolean playerBInTeamA = teamAPlayers.stream().anyMatch(p -> p.getString("uniqueId").equals(playerB.toString()));

                        boolean playerADead = false;
                        boolean playerBDead = false;

                        // Statut isDead pour Player A
                        if (playerAInTeamA) {
                            playerADead = teamAPlayers.stream()
                                    .filter(p -> p.getString("uniqueId").equals(playerA.toString()))
                                    .findFirst()
                                    .map(p -> p.getBoolean("isDead"))
                                    .orElse(false);
                        } else {
                            playerADead = teamBPlayers.stream()
                                    .filter(p -> p.getString("uniqueId").equals(playerA.toString()))
                                    .findFirst()
                                    .map(p -> p.getBoolean("isDead"))
                                    .orElse(false);
                        }

                        // Statut isDead pour Player B
                        if (playerBInTeamA) {
                            playerBDead = teamAPlayers.stream()
                                    .filter(p -> p.getString("uniqueId").equals(playerB.toString()))
                                    .findFirst()
                                    .map(p -> p.getBoolean("isDead"))
                                    .orElse(false);
                        } else if (!playerA.equals(playerB)) {
                            playerBDead = teamBPlayers.stream()
                                    .filter(p -> p.getString("uniqueId").equals(playerB.toString()))
                                    .findFirst()
                                    .map(p -> p.getBoolean("isDead"))
                                    .orElse(false);
                        }

                        // Comptage des victoires
                        if (playerADead && !playerBDead) {
                            playerBWins++;
                        } else if (playerBDead && !playerADead) {
                            playerAWins++;
                        } else if (playerA.equals(playerB)) {
                            // Si même joueur, comptage simple team vs autre
                            boolean anyTeamADead = teamAPlayers.stream().anyMatch(p -> p.getBoolean("isDead"));
                            boolean anyTeamBDead = teamBPlayers.stream().anyMatch(p -> p.getBoolean("isDead"));

                            if (!anyTeamADead && anyTeamBDead) {
                                playerAWins++;
                            } else if (anyTeamADead && !anyTeamBDead) {
                                playerBWins++;
                            }
                        }
                    }

                    return Pair.of(playerAWins, playerBWins);
                });
    }


    public Mono<UpdateResult> saveMatch(EngineMatch match) {
        return Mono.from(collection.replaceOne(
                Filters.eq("_id", match.getId().toString()),
                Document.parse(gson.toJson(match)),
                new ReplaceOptions().upsert(true)));
    }

    @Override
    public <T> Flux<T> find(Class<T> clazz, Bson query) {
        return Flux.from(collection.find(query)).map(document -> gson.fromJson(document.toJson(JSON_WRITER_SETTINGS), clazz));
    }

    public Mono<BulkWriteResult> bulkWrite(List<WriteModel<Document>> writeModels) {
        if (writeModels == null || writeModels.isEmpty()) {
            return Mono.empty();
        }
        return Mono.from(collection.bulkWrite(writeModels));
    }

    public BulkWriteResult bulkWriteSync(List<WriteModel<Document>> writeModels) {
        if (writeModels == null || writeModels.isEmpty()) {
            return null;
        }
        return bulkWrite(writeModels).block();
    }

    public Mono<BulkWriteResult> bulkSaveMatches(List<EngineMatch> matches) {
        if (matches == null || matches.isEmpty()) {
            return Mono.empty();
        }

        List<WriteModel<Document>> writeModels = new ArrayList<>();
        for (EngineMatch match : matches) {
            Document matchDoc = Document.parse(gson.toJson(match));
            writeModels.add(new ReplaceOneModel<>(
                    Filters.eq("_id", match.getId().toString()),
                    matchDoc,
                    new ReplaceOptions().upsert(true)
            ));
        }

        return bulkWrite(writeModels);
    }
}
