package org.dollar.DamageInfo;


import net.bytebuddy.asm.Advice;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class ApplyPowersAdvice {

    @Advice.OnMethodEnter
    public static void enter(
            @Advice.This Object This,
            @Advice.Origin Method method,
            @Advice.AllArguments Object[] args)
    {
        System.out.println("DamageInfo method: " + method.getName());
        if (method.getName().equals("applyPowers"))
        {
            try {
                // 获取局部变量信息
                Class<?> damageInfo = This.getClass();
                Field isModified = damageInfo.getField("isModified");
                System.out.println("This isModified:\t" + isModified.getBoolean(This));
                Field owner = damageInfo.getField("owner");
                Object obj = owner.get(This);
                if(obj == null)
                {
                    System.out.println("This owner 未初始化");
                    return;
                }
                // Object obj = owner.get(damageInfo);
                Class<?> ownerCreature = obj.getClass();

                Field thisIsPlayer = ownerCreature.getField("isPlayer");

                Field base = damageInfo.getField("base");
                System.out.println("This base:\t" + base.getInt(This));
                Field output = damageInfo.getField("output");
                System.out.println("This output:\t" + output.getInt(This));

                output.setInt(This, 0);
                base.setInt(This, 0);

                Class<?> targetClass = args[1].getClass();
                Field isPlayer = targetClass.getField("isPlayer");
                System.out.println("target isPlayer:\t" + isPlayer.getBoolean(args[1]));
                Class<?> ownerClass = args[0].getClass();
                Field ownerIsPlayer = targetClass.getField("isPlayer");
                System.out.println("owner isPlayer:\t" + ownerIsPlayer.getBoolean(args[0]));
                System.out.println("This isPlayer:\t" + thisIsPlayer.getBoolean(obj));
                Field itemsField = ownerCreature.getField("powers");

                // 检查字段类型是否为ArrayList
                    // 获取字段值（转换为ArrayList）
                @SuppressWarnings("unchecked")
                ArrayList<Object> itemsList = (ArrayList<Object>) itemsField.get(obj);
                for (Object o : itemsList) {
                    System.out.println(o.getClass().getName());
                }

                Field currentHealthIronclad = targetClass.getField("currentHealth");
                System.out.println("target currentHealth:\t" + currentHealthIronclad.getInt(args[1]));
                Field ownerCurrentHealthIronclad = ownerClass.getField("currentHealth");
                System.out.println("owner currentHealth:\t" + ownerCurrentHealthIronclad.getInt(args[0]));
                currentHealthIronclad.setInt(args[1], 100);
                System.out.println("角色血量修正为:\t" + currentHealthIronclad.getInt(args[1]));
                System.out.println("----------------------------------------------");
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

    }
}

