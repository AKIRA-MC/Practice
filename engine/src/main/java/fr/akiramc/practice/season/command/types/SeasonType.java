package fr.akiramc.practice.season.command.types;

import fr.akiramc.bukkit.command.parameter.PType;
import fr.akiramc.practice.season.SeasonHandler;
import fr.akiramc.shared.profile.practice.PracticeSeason;
import lombok.RequiredArgsConstructor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@RequiredArgsConstructor
public class SeasonType implements PType<PracticeSeason> {
    private final SeasonHandler seasonHandler;

    @Override
    public PracticeSeason transform(CommandSender commandSender, String s) {
        if (s.equalsIgnoreCase("default")) {
            return null;
        }

        int nullableNumber = -1;
        try {
            nullableNumber = Integer.parseInt(s);
        } catch (NumberFormatException ignored) {
        }

        int finalNullableNumber = nullableNumber;

        return Arrays.stream(PracticeSeason.values()).filter(other -> {
            if (finalNullableNumber != -1 && other.getId() == finalNullableNumber) {
                return true;
            }

            return other.getName().equalsIgnoreCase(s);
        }).findFirst().orElse(null);
    }

    @Override
    public List<String> complete(Player player, String s) {
        List<String> values = new ArrayList<>();
        for (PracticeSeason value : PracticeSeason.values()) {
            values.add(value.getName());
            values.add(String.valueOf(value.getId()));
        }

        List<String> completions = new ArrayList<>();
        for (String value : values) {
            if (value.toLowerCase().startsWith(s.toLowerCase())) {
                completions.add(value);
            }
        }

        return completions;
    }
}
