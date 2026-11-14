package com.shatteredpixel.shatteredpixeldungeon.items.remains.nba;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ArtifactRecharge;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.Scrunchie;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.quick.AssassinsKunai;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.quick.QuickWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

import java.util.ArrayList;

public class MikaRemain extends NbaRemainsItem{

    {
        image = ItemSpriteSheet.NBARemains.MIKA_REMAIN;
        defaultAction = AC_SMASH;
    }

    public static final String AC_SMASH =  "SMASH";

    @Override
    protected void doEffect(Hero hero) {
        //no use of this
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.remove(AC_USE);
        actions.add(AC_SMASH);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_SMASH) ){
            usesTargeting = true;
            curUser = hero;
            curItem = this;
            GameScene.selectCell(smasher);
        }
    }

    private CellSelector.Listener smasher = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer target ) {

            if (target == null) return;

            Hero hero = curUser;

            if (target == curUser.pos){
                GLog.w(Messages.get(Scrunchie.class, "invalid_target"));
                return;
            }

            if (!Dungeon.level.adjacent(curUser.pos, target)) {
                GLog.w(Messages.get(Scrunchie.class, "not_adjacent"));
                return;
            }


            if (target > 0 && Dungeon.level.solid[target] && target < Dungeon.level.map.length) {
                if (!Dungeon.level.canBreakWall(target)) {
                    GLog.w(Messages.get(Scrunchie.class, "cannot_break"));
                    return;
                }

                curUser.busy();
                curUser.sprite.attack(target, new Callback() {
                    @Override
                    public void call() {
                        if (Dungeon.level.breakWall(target)) {

                            Catalog.countUse(curItem.getClass());
                            curItem.detach(hero.belongings.backpack);

                            if (Dungeon.level.heroFOV[ target ]){
                                CellEmitter.get( target - Dungeon.level.width() ).start(Speck.factory(Speck.ROCK), 0.07f, 10);
                            }
                            CellEmitter.get( target ).start(Speck.factory(Speck.ROCK), 0.07f, 10);
                            Sample.INSTANCE.play(Assets.Sounds.ROCKS);
                            curUser.spendAndNext(1);
                            curUser.sprite.idle();

                            if (curUser.hasTalent(Talent.MIKA_T1_1)) {
                                Buff.prolong(curUser, Talent.DestructionInstinct.class, Talent.DestructionInstinct.DURATION);
                            }

                        }
                    }
                });
            } else {
                GLog.w(Messages.get(Scrunchie.class, "invalid_target"));
                return;
            }

        }
        @Override
        public String prompt() {
            return Messages.get(QuickWeapon.class, "prompt");
        }
    };
}
