package com.shatteredpixel.shatteredpixeldungeon.items.remains.nba;

import static com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing.cleanse;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class MariRemain extends NbaRemainsItem{

    {
        image = ItemSpriteSheet.NBARemains.MARI_REMAIN;
    }

    @Override
    protected void doEffect(Hero hero) {
        for (Buff b : hero.buffs()){
            if (b.type == Buff.buffType.NEGATIVE
                    && !(b instanceof AllyBuff)
                    && !(b instanceof LostInventory)){
                b.detach();
            }
        }
        Buff.prolong(hero, PotionOfCleansing.Cleanse.class, Actor.TICK + (float) Math.ceil(Dungeon.scalingDepth()/5));
        new Flare( 6, 32 ).color(0xFF4CD2, true).show( curUser.sprite, 2f );
    }
}
