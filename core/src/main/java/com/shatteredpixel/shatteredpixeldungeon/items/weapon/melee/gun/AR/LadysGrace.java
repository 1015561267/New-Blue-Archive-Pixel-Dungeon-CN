package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.AR;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.CounterBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Snipe;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.mari.MariTrinity;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.miracles.MindBind;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class LadysGrace extends AR implements SpecialGun {

    public static final String AC_STAMP    = "STAMP";

    {
        image = ItemSpriteSheet.LADYSGRACE;
        tier = 4;
    }

    @Override
    public Bullet knockBullet() {
        return new LadysGrace.LadysGraceBullet();
    }

    public class LadysGraceBullet extends ARBullet {
        @Override
        public int proc(Char attacker, Char defender, int damage) {
            if(attacker instanceof Hero){
                Buff.affect(attacker, Stamp.class).countUp(1);
            }
            return super.proc(attacker, defender, damage);
        }
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if(hero.buff(Stamp.class)!=null && hero.buff(Stamp.class).count() >= hero.buff(Stamp.class).countCap){
            actions.add(AC_STAMP);
        }
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);
        if (action.equals(AC_STAMP)) {
            GameScene.selectCell(stamper);
        }
    }

    private CellSelector.Listener stamper = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer target ) {
            if (target != null) {
                if (target == curUser.pos) {

                    curUser.buff(Stamp.class).detach();
                } else {
                    Char temp = Actor.findChar(target);

                    if(temp.alignment == Char.Alignment.ALLY){

                        curUser.buff(Stamp.class).detach();
                    }else {

                    }
                }
            }
        }
        @Override
        public String prompt() {
            return Messages.get(SpiritBow.class, "prompt");
        }
    };


    public static class Recipe extends SpecialGun.BaseRecipe {

        @Override
        public Class<? extends Gun> ingredients() {
            return AR.class;
        }

        @Override
        public Class<? extends Gun> result() {
            return LadysGrace.class;
        }

        @Override
        public int cost(ArrayList<Item> ingredients) {
            return 10;
        }
    }



    public static class Stamp extends CounterBuff {

        {
            type = buffType.POSITIVE;
            announced = true;
        }

        public static final int countCap = 5;

        private static final String CHARGE = "charge";

        @Override
        public void countUp(float inc) {
            if (count() < countCap) {
                super.countUp(inc);

                if(count() >= countCap){

                }
            }
        }
    }
}
