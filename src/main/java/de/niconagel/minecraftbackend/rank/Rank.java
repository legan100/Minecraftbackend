package de.niconagel.minecraftbackend.rank;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.entity.Player;

import java.util.ArrayList;

@NoArgsConstructor
@Getter
@Setter
public class Rank {

    private int rank;
    private String rankName;
    private Prefix prefix;
    private Suffix suffix;
    private ArrayList<String> permissions;
    private ArrayList<Player> players = new ArrayList<>();


}
