package fr.akiramc.velocity.util.action;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import net.kyori.adventure.text.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class ActionBarHandler {
    private final VelocityEngine velocityEngine;

    private final Map<UUID, Queue<ActionBarValue>> actionBarValues = new ConcurrentHashMap<>();

    public ActionBarHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
        this.startActionBarTask();
    }

    public void addActionBarValue(Player player, ActionBarValue actionBarValue) {
        UUID uniqueId = player.getUniqueId();
        if (actionBarValues.containsKey(uniqueId)) {
            Queue<ActionBarValue> values = this.actionBarValues.get(uniqueId);

            values.removeIf(actionBarValue1 -> actionBarValue1.getId().equals(actionBarValue.getId()));
            values.add(actionBarValue);

            actionBarValues.put(uniqueId, values);
        } else {
            actionBarValues.put(uniqueId, new ConcurrentLinkedQueue<>(Collections.singletonList(actionBarValue)));
        }
    }

    public void removeActionBarValue(Player player, String id) {
        if (actionBarValues.containsKey(player.getUniqueId())) {
            actionBarValues.get(player.getUniqueId()).removeIf(actionBarValue -> id.equals(actionBarValue.getId()));
        }
    }

    public Collection<ActionBarValue> getActionBarValues(Player player) {
        UUID uniqueId = player.getUniqueId();
        if (!actionBarValues.containsKey(uniqueId)) {
            return Collections.emptySet();
        }
        return Collections.unmodifiableCollection(actionBarValues.get(uniqueId));
    }

    public Component getFinalRender(Player player) {
        if (!actionBarValues.containsKey(player.getUniqueId())) {
            return null;
        }

        List<ActionBarValue> actionBarSorted = new ArrayList<>(this.actionBarValues.get(player.getUniqueId()));
        actionBarSorted.sort(Comparator.comparing(ActionBarValue::getName));

        for (ActionBarValue actionBarValue : actionBarSorted) {
            if (!actionBarValue.isPermanent() && System.currentTimeMillis() - actionBarValue.getTime() > 1500) {
                removeActionBarValue(player, actionBarValue.getId());
            }
        }

        if (actionBarSorted.isEmpty()) {
            return null;
        }

        StringBuilder stringBuilder = new StringBuilder("§8» ");
        for (ActionBarValue actionBarValue : actionBarSorted) {

            if (stringBuilder.toString().length() > 4) {
                stringBuilder.append(" §8┃ ");
            }
            stringBuilder.append("§f");
            if (!actionBarValue.getName().isEmpty()) {
                stringBuilder.append(actionBarValue.getName()).append(": ");
            }
            stringBuilder.append("§f");
            stringBuilder.append(actionBarValue.getValue());
        }

        stringBuilder.append(" §8«");
        return Component.text(stringBuilder.toString());
    }

    public void startActionBarTask() {
        new ActionBarTask(velocityEngine, this);
    }
}
