package fr.rhodless.velocity.command.parameter;

import fr.rhodless.velocity.command.annotations.Param;
import lombok.Getter;

@Getter
public class PData {

    private final String name;
    private final boolean wildcard;
    private final String baseValue;
    private final boolean required;
    private final String[] tabComplete;
    private final Class<?> clazz;


    public PData(Param parameter, Class<?> clazz) {
        this.name = parameter.name();
        this.wildcard = parameter.wildcard();
        this.baseValue = parameter.baseValue();
        this.required = baseValue.equalsIgnoreCase("");
        this.tabComplete = parameter.tabCompleteFlags();
        this.clazz = clazz;
    }
}
