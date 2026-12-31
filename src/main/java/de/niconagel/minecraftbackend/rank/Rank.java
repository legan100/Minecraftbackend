package de.niconagel.minecraftbackend.rank;

import org.bukkit.entity.Player;

import java.util.ArrayList;

public class Rank {

    private int rank;
    private String rankName;
    private Prefix prefix;
    private Suffix suffix;
    private ArrayList<String> permissions;
    private ArrayList<Player> players = new ArrayList<>();

}
