package org.dollar.dungeons;

import net.bytebuddy.asm.Advice;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class AbstractDungeon {
    @Advice.OnMethodEnter
    public static void enter(
            @Advice.Origin Class<?> clazz,
            @Advice.Origin Method method,
            @Advice.AllArguments Object[] args,
            @Advice.This(optional = true) Object instance) throws NoSuchFieldException, IllegalAccessException {

        System.out.println("availableRoomCount\t" + args[1]);
        // 因为每条线路上必须有一个商店，休息点，精英怪，开局第一个怪物房
        // 还有宝藏房，所以必须-5
        int eventRoom = (int)args[1] -5;
        Field shopRoomChance = clazz.getDeclaredField("shopRoomChance");

        shopRoomChance.set(null, 1);

        Field eventRoomChance = clazz.getDeclaredField("eventRoomChance");
        eventRoomChance.set(null, eventRoom);

        Field restRoomChance = clazz.getDeclaredField("restRoomChance");
        restRoomChance.set(null, 1);

        Field treasureRoomChance = clazz.getDeclaredField("treasureRoomChance");
        treasureRoomChance.set(null, 1);

        Field eliteRoomChance = clazz.getDeclaredField("eliteRoomChance");
        eliteRoomChance.set(null, 1);

    }
}
