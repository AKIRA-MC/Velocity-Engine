package fr.akiramc.velocity.server.mode;

import com.velocitypowered.api.command.CommandSource;
import fr.akiramc.shared.API;
import fr.akiramc.shared.mode.ClientModeType;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.mode.ModeHandler;
import fr.akiramc.shared.mode.npc.ModeNPC;
import fr.akiramc.shared.mode.price.ClientPriceType;
import fr.akiramc.shared.mode.price.ModePrice;
import fr.akiramc.shared.mode.statistics.ClientStatisticsType;
import fr.akiramc.shared.mode.statistics.ModeStatistics;
import fr.akiramc.shared.mode.statistics.StatisticsType;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.rank.RankHandler;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.server.ServerData;
import fr.akiramc.shared.server.ServerType;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeServerData;
import fr.akiramc.shared.server.bukkit.impl.mode.ModeStatus;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.HoverEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = "mode", displayName = "Mode", helpCommand = "help", weight = RankWeight.ADMIN)
public class ModeCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "list", weight = RankWeight.ADMIN)
    public void list(CommandSource commandSource) {
        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();

        if (modeHandler.getModes().isEmpty()) {
            commandSource.sendMessage(CC.parseText("Il n'y a aucun mode sur le serveur."));
            return;
        }

        commandSource.sendMessage(Component.empty());
        commandSource.sendMessage(CC.parseText(" §6§l┃§e §lMode§7 » §f" + modeHandler.getModes().size()));
        commandSource.sendMessage(Component.empty());
        for (Mode mode : modeHandler.getModes()) {
            TextComponent.Builder component = Component.text();
            component.append(CC.parseText(" §f▪ §6" + mode.getName() + " §8- §f" + mode.getId()));
            ModeNPC modeNPC = mode.getNpc();
            ModePrice modePrice = mode.getPrice();
            ModeStatistics modeStatistics = mode.getStatistics();

            Component baseComponent = CC.parseText("§6Informations\n" + "\n" +
                    "§8» §7ID: §f" + mode.getId() + "\n" +
                    "§8» §7Créé: §f" + TimeUtil.formatDate(mode.getCreatedAt()) + "\n" +
                    "§8» §7Weight: §f" + mode.getWeight() + "\n" +
                    "§8» §7Priority: §f" + mode.getPriority() + "\n" +
                    "§8» §7Version: §f" + mode.getVersion() + "\n" +
                    "§8» §7Item: §f" + mode.getDisplayItem() + "\n" +
                    " " + "\n" +
                    "§8» §7Nom: §f" + mode.getName() + "\n" +
                    "§8» §7Service: §f" + mode.getServiceName() + "\n" +
                    "§8» §7Nom d'affichage: §f" + mode.getDisplayName() + "\n" +
                    "§8» §7Documentation: §f" + mode.getDocumentation() + "\n" +
                    " " + "\n" +
                    "§8» §7Statut: " + (mode.isEnable() ? "§aOui" : "§cNon") + "\n" +
                    "§8» §7Invisible: " + (mode.isInvisible() ? "§aOui" : "§cNon") + "\n" +
                    "§8» §7Privé: " + (mode.isOnlyPrivate() ? "§aOui" : "§cNon") + "\n" +
                    "§8» §7Développement: " + (mode.isDevMode() ? "§aOui" : "§cNon") + "\n" +
                    "§8» §7Hostable: " + (mode.isHostable() ? "§aOui" : "§cNon") + "\n" +
                    "§8» §7Queue: " + (mode.isQueue() ? "§aOui" : "§cNon") + "\n" +
                    " " + "\n" +
                    "§8» §7NPC: " + (modeNPC.isEnable() ? "§aOui" : "§cNon") + "\n" +
                    " §8• §7X: §f" + modeNPC.getX() + "\n" +
                    " §8• §7Y: §f" + modeNPC.getY() + "\n" +
                    " §8• §7Z: §f" + modeNPC.getZ() + "\n" +
                    " §8• §7Yaw: §f" + modeNPC.getYaw() + "\n" +
                    " §8• §7Pitch: §f" + modeNPC.getPitch() + "\n" +
                    " " + "\n" +
                    "§8» §7Prix: " + (modePrice.isEnable() ? "§aOui" : "§cNon") + "\n" +
                    " §8• §7Type: §f" + modePrice.getType().getName() + "\n" +
                    " §8• §7Prix: §f" + modePrice.getPrice() + "\n" +
                    " " + "\n" +
                    "§8» §7Statistics: " + (modeStatistics.isEnable() ? "§aOui" : "§cNon") + "\n" +
                    " §8• §7Type: §f" + modeStatistics.getStatistic().getName() + "\n" +
                    " " + "\n"
            );

            Set<UUID> uuids = new HashSet<>();
            uuids.addAll(mode.getPermissions());
            uuids.addAll(mode.getUnlimitedHosts());
            uuids.addAll(mode.getBlacklists());

            Map<UUID, String> usernames = API.getProfileHandler().getUsernames(uuids);

            baseComponent = baseComponent.append(CC.parseText("§8» §7Permissions:\n"));
            for (UUID uuid : mode.getPermissions()) {
                baseComponent = baseComponent.append(CC.parseText(" §8• §f" + usernames.get(uuid) + "\n"));
            }
            baseComponent = baseComponent.append(Component.empty());
            baseComponent = baseComponent.append(CC.parseText("§8» §7Unlimited Hosts:\n"));
            for (UUID uuid : mode.getUnlimitedHosts()) {
                baseComponent = baseComponent.append(CC.parseText(" §8• §f" + usernames.get(uuid) + "\n"));
            }
            baseComponent = baseComponent.append(Component.empty());
            baseComponent = baseComponent.append(CC.parseText("§8» §7Blacklists:\n"));
            for (UUID uuid : mode.getBlacklists()) {
                baseComponent = baseComponent.append(CC.parseText(" §8• §f" + usernames.get(uuid) + "\n"));
            }

            component.hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, baseComponent));

            commandSource.sendMessage(component.build());
        }
        commandSource.sendMessage(Component.empty());
    }

    @SubCommand(names = "create", weight = RankWeight.ADMIN)
    public void create(CommandSource sender, @Param(name = "id") String id, @Param(name = "name") String name, @Param(name = "type", wildcard = true) String type) {
        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();

        if (modeHandler.getMode(id) != null) {
            sender.sendMessage(CC.prefix("§cUn mode avec l'id §l" + id + "§c existe déjà.", CC.AKIRA_PREFIX));
            return;
        }

        ClientModeType modeType = ClientModeType.fromName(type);

        if (modeType == null || modeType == ClientModeType.NONE || modeType.getClientModeClass() == null) {
            sender.sendMessage(CC.prefix("§cLe type de mode §e" + type + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        Mode mode = modeType.createClientMode(id, name);
        modeHandler.addMode(mode);
        sender.sendMessage(CC.prefix("§fLe mode §e" + name + "§f a été §bcréé§f avec §asuccès§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "delete", weight = RankWeight.ADMIN)
    public void delete(CommandSource sender, @Param(name = "mode") Mode mode) {
        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();

        boolean hasServer = false;

        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof ModeServerData modeServerData) {
                if (modeServerData.getGameMode().equals(mode)) {
                    hasServer = true;
                    break;
                }
            }
        }

        if (hasServer) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas supprimer le mode §l" + mode.getId() + "§c tant qu'il y a un serveur en ligne.", CC.AKIRA_PREFIX));
        } else {
            sender.sendMessage(CC.prefix("§fLe mode §e" + mode.getId() + "§f a été §csupprimé§f avec §asuccès§f.", CC.AKIRA_PREFIX));
            modeHandler.removeMode(mode);
        }
    }

    @SubCommand(names = "toggleenable", weight = RankWeight.ADMIN)
    public void toggleEnable(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.setEnable(!mode.isEnable());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe mode §e" + mode.getId() + "§f a été " + (mode.isEnable() ? "§aactivé" : "§cdésactivé") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggleinvisible", weight = RankWeight.ADMIN)
    public void toggleInvisible(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.setInvisible(!mode.isInvisible());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe mode §e" + mode.getId() + "§f a été " + (mode.isInvisible() ? "§ccaché" : "§aaffiché") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggleprivate", weight = RankWeight.ADMIN)
    public void togglePrivate(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.setOnlyPrivate(!mode.isOnlyPrivate());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);

        sender.sendMessage(CC.prefix("§fLe mode §e" + mode.getId() + "§f est " + (mode.isOnlyPrivate() ? "§cuniquement privé" : "§apublic") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggledevmode", weight = RankWeight.ADMIN)
    public void toggleDevMode(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.setDevMode(!mode.isDevMode());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe mode §e" + mode.getId() + "§f a été " + (mode.isDevMode() ? "§aactivé" : "§cdésactivé") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "togglehostable", weight = RankWeight.ADMIN)
    public void toggleHostable(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.setHostable(!mode.isHostable());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe mode §e" + mode.getId() + "§f a été " + (mode.isHostable() ? "§aactivé" : "§cdésactivé") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "togglequeue", weight = RankWeight.ADMIN)
    public void toggleQueue(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.setQueue(!mode.isQueue());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);

        sender.sendMessage(CC.prefix("§fLes queues pour le mode §e" + mode.getId() + "§f ont été " + (mode.isQueue() ? "§aactivées" : "§cdésactivées") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "toggleprice", weight = RankWeight.ADMIN)
    public void togglePrice(CommandSource sender, @Param(name = "mode") Mode mode) {
        boolean hasServer = false;

        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof ModeServerData modeServerData) {
                if (modeServerData.getGameMode().equals(mode) && (modeServerData.getStatus() != ModeStatus.FINISHED && modeServerData.getStatus() != ModeStatus.PLAYING)) {
                    hasServer = true;
                    break;
                }
            }
        }

        if (hasServer) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas modifier le prix du mode §l" + mode.getId() + "§c tant qu'il y a un serveur en ligne.", CC.AKIRA_PREFIX));
            return;
        }

        mode.getPrice().setEnable(!mode.getPrice().isEnable());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe prix pour le mode §e" + mode.getId() + "§f a été " + (mode.getPrice().isEnable() ? "§aactivé" : "§cdésactivé") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "togglestatistics", weight = RankWeight.ADMIN)
    public void toggleStatistics(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.getStatistics().setEnable(!mode.getStatistics().isEnable());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLes statistiques pour le mode §e" + mode.getId() + "§f ont été " + (mode.getStatistics().isEnable() ? "§aactivées" : "§cdésactivées") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setprice", weight = RankWeight.ADMIN)
    public void setPrice(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "price") int price) {
        boolean hasServer = false;

        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof ModeServerData modeServerData) {
                if (modeServerData.getGameMode().equals(mode) && (modeServerData.getStatus() != ModeStatus.FINISHED && modeServerData.getStatus() != ModeStatus.PLAYING)) {
                    hasServer = true;
                    break;
                }
            }
        }

        if (hasServer) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas modifier le prix du mode §l" + mode.getId() + "§c tant qu'il y a un serveur en ligne.", CC.AKIRA_PREFIX));
            return;
        }

        mode.getPrice().setPrice(price);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe prix pour le mode §e" + mode.getId() + "§f a été défini à §e" + price + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setweight", weight = RankWeight.ADMIN)
    public void setWeight(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "weight") int weight) {
        mode.setWeight(weight);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe poids pour le mode §e" + mode.getId() + "§f a été défini à §e" + weight + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setpriority", weight = RankWeight.ADMIN)
    public void setPriority(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "priority") int priority) {
        mode.setPriority(priority);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa priorité pour le mode §e" + mode.getId() + "§f a été définie à §e" + priority + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setdisplayitem", weight = RankWeight.ADMIN)
    public void setDisplayItem(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "item", wildcard = true) String item) {
        mode.setDisplayItem(item);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fL'item pour le mode §e" + mode.getId() + "§f a été défini à §e" + item + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setversion", weight = RankWeight.ADMIN)
    public void setVersion(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "version") String version) {
        mode.setVersion(version);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa version pour le mode §e" + mode.getId() + "§f a été définie à §e" + version + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setservicename", weight = RankWeight.ADMIN)
    public void setServiceName(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "service") String service) {
        mode.setServiceName(service);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe service pour le mode §e" + mode.getId() + "§f a été défini à §e" + service + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setdisplayname", weight = RankWeight.ADMIN)
    public void setCleanName(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "clean", wildcard = true) String clean) {
        mode.setDisplayName(clean);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe nom affiché pour le mode §e" + mode.getId() + "§f a été défini à §e" + clean + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setname", weight = RankWeight.ADMIN)
    public void setName(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "name", wildcard = true) String name) {
        mode.setName(name);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe nom pour le mode §e" + mode.getId() + "§f a été défini à §e" + name + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "togglenpc", weight = RankWeight.ADMIN)
    public void toggleNPC(CommandSource sender, @Param(name = "mode") Mode mode) {
        mode.getNpc().setEnable(!mode.getNpc().isEnable());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe NPC pour le mode §e" + mode.getId() + "§f a été " + (mode.getNpc().isEnable() ? "§aactivé" : "§cdésactivé") + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setnpcx", weight = RankWeight.ADMIN)
    public void setNPCX(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "x") double x) {
        mode.getNpc().setX(x);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa position X pour le NPC du mode §e" + mode.getId() + "§f a été définie à §e" + x + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setnpcy", weight = RankWeight.ADMIN)
    public void setNPCY(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "y") double y) {
        mode.getNpc().setY(y);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa position Y pour le NPC du mode §e" + mode.getId() + "§f a été définie à §e" + y + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setnpcz", weight = RankWeight.ADMIN)
    public void setNPCZ(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "z") double z) {
        mode.getNpc().setZ(z);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa position Z pour le NPC du mode §e" + mode.getId() + "§f a été définie à §e" + z + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setnpcyaw", weight = RankWeight.ADMIN)
    public void setNPCYaw(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "yaw") float yaw) {
        mode.getNpc().setYaw(yaw);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa rotation Yaw pour le NPC du mode §e" + mode.getId() + "§f a été définie à §e" + yaw + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setnpcpitch", weight = RankWeight.ADMIN)
    public void setNPCPitch(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "pitch") float pitch) {
        mode.getNpc().setPitch(pitch);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa rotation Pitch pour le NPC du mode §e" + mode.getId() + "§f a été définie à §e" + pitch + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setstatistictype", weight = RankWeight.ADMIN)
    public void setStatistic(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "statistic") String statistic) {
        ClientStatisticsType statisticsType = ClientStatisticsType.fromName(statistic);

        if (statisticsType == null || statisticsType == ClientStatisticsType.NONE || statisticsType.getFunction() == null) {
            sender.sendMessage(CC.prefix("§cLa statistique §l" + statistic + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        mode.getStatistics().setStatistic(statisticsType.getName());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa statistique pour le mode §e" + mode.getId() + "§f a été définie à §e" + statistic + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setpricetype", weight = RankWeight.ADMIN)
    public void setPriceType(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "type") String type) {
        ClientPriceType priceType = ClientPriceType.fromName(type);

        if (priceType == null || priceType == ClientPriceType.NONE) {
            sender.sendMessage(CC.prefix("§cLe type de prix §l" + type + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        boolean hasServer = false;

        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof ModeServerData modeServerData) {
                if (modeServerData.getGameMode().equals(mode) && (modeServerData.getStatus() != ModeStatus.FINISHED && modeServerData.getStatus() != ModeStatus.PLAYING)) {
                    hasServer = true;
                    break;
                }
            }
        }

        if (hasServer) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas modifier le type de prix du mode §l" + mode.getId() + "§c tant qu'il y a un serveur en ligne.", CC.AKIRA_PREFIX));
            return;
        }

        mode.getPrice().setType(priceType.getName());
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe type de prix pour le mode §e" + mode.getId() + "§f a été défini à §e" + type + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "addpermission", weight = RankWeight.ADMIN)
    public void addPermission(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "player") String name) {

        UUID uuid = API.getProfileHandler().getUniqueId(name);
        if (uuid == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §l" + name + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.addPermission(uuid);
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa permission pour le joueur §e" + name + "§f a été §aajoutée§f au mode §e" + mode.getId() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removepermission", weight = RankWeight.ADMIN)
    public void removePermission(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "player") String name) {
        UUID uuid = API.getProfileHandler().getUniqueId(name);
        if (uuid == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §l" + name + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.removePermission(uuid);
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa permission pour le joueur §e" + name + "§f a été §csupprimée§f du mode §e" + mode.getId() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "clearpermissions", weight = RankWeight.ADMIN)
    public void clearPermissions(CommandSource sender, @Param(name = "mode") Mode mode) {
        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.clearPermissions();
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fLes permissions pour le mode §e" + mode.getId() + "§f ont été §csupprimées§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "addunlimitedhost", weight = RankWeight.ADMIN)
    public void addUnlimitedHost(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "player") String name) {
        UUID uuid = API.getProfileHandler().getUniqueId(name);
        if (uuid == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §l" + name + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.addUnlimitedHost(uuid);
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fL'hôte illimité pour le joueur §e" + name + "§f a été §aajouté§f au mode §e" + mode.getId() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removeunlimitedhost", weight = RankWeight.ADMIN)
    public void removeUnlimitedHost(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "player") String name) {
        UUID uuid = API.getProfileHandler().getUniqueId(name);
        if (uuid == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §l" + name + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        boolean hasServer = false;

        for (ServerData serverData : API.getServerHandler().getServers(ServerType.BUKKIT)) {
            if (serverData instanceof ModeServerData modeServerData) {
                if (modeServerData.getGameMode().equals(mode) &&
                        (modeServerData.getStatus() != ModeStatus.FINISHED && modeServerData.getStatus() != ModeStatus.PLAYING) &&
                        modeServerData.getHostUniqueId() != null && modeServerData.getHostUniqueId().equals(uuid)) {
                    hasServer = true;
                    break;
                }
            }
        }

        if (hasServer) {
            sender.sendMessage(CC.prefix("§cTu ne peux pas supprimer l'hôte illimité du mode §l" + mode.getId() + "§c tant qu'il y a un serveur en ligne.", CC.AKIRA_PREFIX));
            return;
        }

        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.removeUnlimitedHost(uuid);
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fL'hôte illimité pour le joueur §e" + name + "§f a été §csupprimé§f du mode §e" + mode.getId() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "clearunlimitedhosts", weight = RankWeight.ADMIN)
    public void clearUnlimitedHosts(CommandSource sender, @Param(name = "mode") Mode mode) {
        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.clearUnlimitedHosts();
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fLes hôtes illimités pour le mode §e" + mode.getId() + "§f ont été §csupprimés§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "addblacklist", weight = RankWeight.ADMIN)
    public void addBlacklist(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "player") String name) {
        UUID uuid = API.getProfileHandler().getUniqueId(name);
        if (uuid == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §l" + name + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.addBlacklist(uuid);
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe joueur §e" + name + "§f a été §aajouté§f à la §cblacklist§f du mode §e" + mode.getId() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "removeblacklist", weight = RankWeight.ADMIN)
    public void removeBlacklist(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "player") String name) {
        UUID uuid = API.getProfileHandler().getUniqueId(name);
        if (uuid == null) {
            sender.sendMessage(CC.prefix("§cLe joueur §l" + name + "§c n'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.removeBlacklist(uuid);
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fLe joueur §e" + name + "§f a été §csupprimé§f de la §cblacklist§f du mode §e" + mode.getId() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "clearblacklists", weight = RankWeight.ADMIN)
    public void clearBlacklists(CommandSource sender, @Param(name = "mode") Mode mode) {
        ModeHandler modeHandler = velocityEngine.getClientAPI().getModeHandler();
        mode.clearBlacklists();
        modeHandler.updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa §cblacklist§f pour le mode §e" + mode.getId() + "§f a été §csupprimée§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "setdocumentation", weight = RankWeight.ADMIN)
    public void setDocumentation(CommandSource sender, @Param(name = "mode") Mode mode, @Param(name = "documentation") String documentation) {
        mode.setDocumentation(documentation);
        velocityEngine.getClientAPI().getModeHandler().updateMode(mode);
        sender.sendMessage(CC.prefix("§fLa documentation pour le mode §e" + mode.getId() + "§f a été définie à §e" + documentation + "§f.", CC.AKIRA_PREFIX));
    }
}
