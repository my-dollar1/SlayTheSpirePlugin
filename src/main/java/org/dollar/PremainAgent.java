package org.dollar;

import java.lang.instrument.Instrumentation;
import net.bytebuddy.agent.builder.AgentBuilder;
import net.bytebuddy.asm.Advice;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.matcher.ElementMatchers;
import net.bytebuddy.utility.JavaModule;
import org.dollar.DamageInfo.ApplyPowersAdvice;
import org.dollar.dungeons.AbstractDungeon;
import java.util.Scanner;

import static net.bytebuddy.agent.builder.AgentBuilder.*;

public class PremainAgent {
    private static volatile Instrumentation instrumentation;
    public static void premain(String agentArgs, Instrumentation inst) {
        instrumentation = inst;
        // Scanner scanner = new Scanner(String.valueOf(System.out));
        ByteBuddyAgent();
    }

    public static void ByteBuddyAgent() {
        System.out.println("ByteBuddyAgent");

        new Default()
                .disableClassFormatChanges()
                .with(AgentBuilder.RedefinitionStrategy.RETRANSFORMATION)
                .with(InitializationStrategy.NoOp.INSTANCE)
                .with(TypeStrategy.Default.REDEFINE)
                .type(ElementMatchers.named("com.megacrit.cardcrawl.cards.DamageInfo"))
                .transform((builder, typeDescription, classLoader, javaModule, protectionDomain) ->
                        builder.visit(Advice.to(ApplyPowersAdvice.class)
                                        .on(ElementMatchers.named("applyPowers"))))

                .type(ElementMatchers.named("com.megacrit.cardcrawl.dungeons.AbstractDungeon"))
                .transform((builder, typeDescription, classLoader, javaModule, protectionDomain) ->
                        builder.visit(Advice.to(AbstractDungeon.class)
                                .on(ElementMatchers.named("generateRoomTypes")
                                        .and(ElementMatchers.isPrivate())
                                        .and(ElementMatchers.isStatic()))))
                .with(new AgentListener())
                .installOn(instrumentation);
    }

    public static class AgentListener implements Listener {
        @Override
        public void onComplete(String s, ClassLoader classLoader, JavaModule javaModule, boolean b) {
            // System.out.println("onComplete:\t" + s);
        }

        public AgentListener() {
            super();
        }

        @Override
        public void onDiscovery(String s, ClassLoader classLoader, JavaModule javaModule, boolean b) {
            //System.out.println("onDiscovery:\t"+ s);
        }

        @Override
        public void onTransformation(TypeDescription typeDescription, ClassLoader classLoader, JavaModule javaModule, boolean b, DynamicType dynamicType) {
            System.out.println("onTransformation: " + typeDescription.getName());
        }

        @Override
        public void onError(String s, ClassLoader classLoader, JavaModule javaModule, boolean b, Throwable throwable) {
            System.out.println("onError：\t" + s + "\t" + throwable.getMessage());
        }

        @Override
        public void onIgnored(TypeDescription typeDescription, ClassLoader classLoader, JavaModule javaModule, boolean b) {
            //System.out.println("onIgnored:\t" + typeDescription.getName());
        }
    }
}
