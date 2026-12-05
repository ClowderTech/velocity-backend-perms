package com.clowdertech.velocitybackendperms.utils;

import java.util.ArrayList;
import java.util.List;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.permission.Tristate;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.RegisteredServer;

public class Detectables {
    public static List<Player> detectablePlayers(ProxyServer proxyServer, CommandSource source) {
        List<Player> players = new ArrayList<Player>();

        for (RegisteredServer server : proxyServer.getAllServers()) {
            for (Player player : server.getPlayersConnected()) {
                if (source.getPermissionValue("velocity.server."
                        + server.getServerInfo().getName()) != Tristate.FALSE) {
                    players.add(player);
                } else if (source instanceof Player && player.getUniqueId().equals(((Player) source).getUniqueId())) {
                    players.add(player);
                } else {
                    continue;
                }
            }
        }

        return players;
    }

    public static List<String> detectablePlayersStrings(ProxyServer proxyServer, CommandSource source,
            String currentlyComplete) {
        if (currentlyComplete.isBlank()) {
            return detectablePlayers(proxyServer, (Player) source).stream().map(player -> player.getUsername())
                    .toList();
        }

        return detectablePlayers(proxyServer, (Player) source).stream().map(player -> player.getUsername())
                .filter(name -> name.toLowerCase().startsWith(currentlyComplete.toLowerCase())).toList();
    }

    public static List<RegisteredServer> detectableServers(ProxyServer proxyServer, CommandSource source) {
        List<RegisteredServer> servers = new ArrayList<RegisteredServer>();

        for (RegisteredServer server : proxyServer.getAllServers()) {
            if (source.getPermissionValue("velocity.server."
                    + server.getServerInfo().getName()) != Tristate.FALSE) {
                servers.add(server);
            }

            continue;
        }
        ;

        return servers;
    }

    public static List<String> detectableServersStrings(ProxyServer proxyServer, CommandSource source,
            String currentlyComplete) {
        if (currentlyComplete.isBlank()) {
            return detectableServers(proxyServer, source).stream().map(server -> server.getServerInfo().getName())
                    .toList();
        }

        return detectableServers(proxyServer, source).stream().map(server -> server.getServerInfo().getName())
                .filter(name -> name.toLowerCase().startsWith(currentlyComplete.toLowerCase())).toList();
    }
}
