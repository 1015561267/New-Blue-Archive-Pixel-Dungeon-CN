package com.shatteredpixel.shatteredpixeldungeon.items.trinkets;

import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class UnderageProhibition extends Trinket{

    {
        image = ItemSpriteSheet.UNDERAGE_PROHIBITION;
    }

    @Override
    protected int upgradeEnergyCost() {
        //6 -> 8(14) -> 12(26) -> 16(42)
        return 8+4*level();
    }

    @Override
    public String statsDesc() {
        if (isIdentified()){
            return Messages.get(this, "stats_desc", retryTime(buffedLvl()));
        } else {
            return Messages.get(this, "stats_desc", retryTime(0));
        }
    }

    public static int retryTime(){
        return retryTime(trinketLevel(UnderageProhibition.class));
    }

    public static int retryTime( int level ){
        switch (level){
            default:
                return 0;
            case 0:
                return 1;
            case 1:
                return 3;
            case 2:
                return 5;
            case 3:
                return 100;
        }
    }
}
