package fr.akiramc.velocity.util.action;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ActionBarValue {
    private final String id;
    private final String name;
    private final String value;
    private final long time = System.currentTimeMillis();
    private final boolean permanent;

    public ActionBarValue(String id, String name, String value) {
        this(id, name, value, false);
    }

    public ActionBarValue(String id, String value) {
        this(id, "", value, false);
    }

}
