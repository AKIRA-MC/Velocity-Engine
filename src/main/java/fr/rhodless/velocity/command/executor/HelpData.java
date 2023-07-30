package fr.rhodless.velocity.command.executor;

import fr.rhodless.velocity.command.annotations.SubCommand;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Method;

@Getter
@RequiredArgsConstructor
public class HelpData {
    private final SubCommand subCommand;
    private final Method method;
}
