package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.AR;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.SPDAction;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invulnerability;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfCleansing;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.Gun;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.gun.SpecialGun;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.Tag;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.input.GameAction;
import com.watabou.noosa.BitmapText;
import com.watabou.noosa.Visual;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class LadysGrace extends AR implements SpecialGun {

    {
        max_round = 5;
        round = max_round;
        image = ItemSpriteSheet.LADYSGRACE_0;
        tier = 4;
    }

    protected StampAction passiveBuff;

    int charge = 0;

    public static final int chargeCap = 5;
    private static final String CHARGE = "charge";

    @Override
    public void storeInBundle(Bundle bundle) {
        super.storeInBundle(bundle);
        bundle.put(CHARGE, charge);
    }

    @Override
    public void restoreFromBundle(Bundle bundle) {
        super.restoreFromBundle(bundle);
        charge = bundle.getInt(CHARGE);
        changeImage(null);
    }

    @Override
    public void activate(Char ch) {
        super.activate(ch);
        if (passiveBuff != null){
            if (passiveBuff.target != null) passiveBuff.detach();
            passiveBuff = null;
        }
        passiveBuff = new StampAction();
        passiveBuff.attachTo(ch);
        changeImage(ch);
    }

    @Override
    public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
        if (super.doUnequip( hero, collect, single )) {
            if (passiveBuff != null) {
                if (passiveBuff.target != null) passiveBuff.detach();
                passiveBuff = null;
            }
            changeImage(hero);
            return true;
        } else {
            changeImage(hero);
            return false;
        }
    }

    public void changeImage(Char ch){
        switch (charge){
            case 0: default: image = ItemSpriteSheet.LADYSGRACE_0;break;
            case 1:image = ItemSpriteSheet.LADYSGRACE_1;break;
            case 2:image = ItemSpriteSheet.LADYSGRACE_2;break;
            case 3:image = ItemSpriteSheet.LADYSGRACE_3;break;
            case 4:image = ItemSpriteSheet.LADYSGRACE_4;break;
            case 5:image = ItemSpriteSheet.LADYSGRACE_5;break;
        }

        updateQuickslot();
        checkforIndicator(ch);
    }

    private void checkforIndicator(Char ch) {

        boolean cancel = true;


        if(ch instanceof Hero && ch!=null && ((Hero)ch).belongings.weapon()!=null && ((Hero)ch).belongings.weapon() instanceof LadysGrace && ((LadysGrace) ((Hero)ch).belongings.weapon()).checkCharge())
        {
            StampIndicator.setAction(passiveBuff);
            cancel = false;
        }

        else if(ch!=null && ((Hero)ch).belongings.secondWep()!=null && ((Hero)ch).belongings.secondWep() instanceof LadysGrace && ((LadysGrace) ((Hero)ch).belongings.secondWep()).checkCharge()){
            StampIndicator.setAction(passiveBuff);
            cancel = false;
        }

        if(cancel){
            StampIndicator.clearAction();
        }
    }

    public static final String AC_STAMP    = "STAMP";

    @Override
    public Bullet knockBullet() {
        return new LadysGrace.LadysGraceBullet();
    }

    public class LadysGraceBullet extends ARBullet {
        @Override
        public int proc(Char attacker, Char defender, int damage) {
            if(attacker instanceof Hero){
                charge = Math.min( charge+1 , chargeCap );
                //Buff.affect(attacker, Stamp.class).countUp(1);
                changeImage(attacker);
            }
            return super.proc(attacker, defender, damage);
        }
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        if(charge == chargeCap && (hero.belongings.weapon()==this || hero.belongings.secondWep()==this)){
        // hero.buff(Stamp.class)!=null && hero.buff(Stamp.class).count() >= hero.buff(Stamp.class).countCap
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

    @Override
    public String defaultAction() {
        //if (charge == chargeCap){
        //    return AC_STAMP;
        //} else {
            return super.defaultAction();
        //}
    }

    public boolean checkCharge(){
        if(charge == 5) return true;
        else return false;
    }

    private CellSelector.Listener stamper = new CellSelector.Listener() {
        @Override
        public void onSelect( Integer target ) {
            if (target != null) {
                if (target == curUser.pos) {
                    Enchanting.show( curUser, new Stamp() );
                    curUser.heal(Math.round(knockBullet().damageRoll(curUser)*0.4f));
                    charge = 0;
                    changeImage(curUser);
                } else {
                    Char temp = Actor.findChar(target);
                    if(temp!=null && temp.alignment == Char.Alignment.ALLY){
                        float buff = Random.Float();
                        Buff.prolong(temp, Bless.class, Random.Int(5,10));
                        if(Random.Float()<=0.7f) {
                            Buff.prolong(temp, PotionOfCleansing.Cleanse.class, Random.Int(4, 8));
                        }
                        if(Random.Float()<=0.3f) {
                            Buff.prolong(temp, Adrenaline.class, Random.Int(3, 6));
                        }
                        if(buff<=0.1f){
                            Buff.prolong(temp, Invulnerability.class, Random.Int(2, 4));
                        }
                        Enchanting.show( curUser, new Stamp() );
                        charge = 0;
                        changeImage(curUser);
                    }else {
                        GLog.i(Messages.get(LadysGrace.class,"unavailable"));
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

    public static class Stamp extends Item{
        {
            image = ItemSpriteSheet.STAMP;
        }
    }

    public static class StampIndicator extends Tag {

        Visual primaryVis;
        Visual secondVis;

        public static StampIndicator.Action action;
        public static StampIndicator instance;

        public StampIndicator() {
            super( 0 );

            instance = this;

            setSize( SIZE, SIZE );
            visible = false;
        }

        @Override
        public GameAction keyAction() {
            return SPDAction.TAG_ACTION;
        }

        @Override
        public void destroy() {
            super.destroy();
            instance = null;
        }

        @Override
        protected synchronized void layout() {
            super.layout();

            if (primaryVis != null){
                if (!flipped)   primaryVis.x = x + (SIZE - primaryVis.width()) / 2f + 1;
                else            primaryVis.x = x + width - (SIZE + primaryVis.width()) / 2f - 1;
                primaryVis.y = y + (height - primaryVis.height()) / 2f;
                PixelScene.align(primaryVis);
                if (secondVis != null){
                    if (secondVis.width() > 16) secondVis.x = primaryVis.center().x - secondVis.width()/2f;
                    else                        secondVis.x = primaryVis.center().x + 8 - secondVis.width();
                    if (secondVis instanceof BitmapText){
                        //need a special case here for text unfortunately
                        secondVis.y = primaryVis.center().y + 8 - ((BitmapText) secondVis).baseLine();
                    } else {
                        secondVis.y = primaryVis.center().y + 8 - secondVis.height();
                    }
                    PixelScene.align(secondVis);
                }
            }
        }

        private boolean needsRefresh = false;

        @Override
        public void update() {
            super.update();

            synchronized (StampIndicator.class) {
                if (!visible && action != null) {
                    visible = true;
                    needsRefresh = true;
                    flash();
                } else {
                    visible = action != null;
                }

                if (needsRefresh) {
                    if (primaryVis != null) {
                        primaryVis.destroy();
                        primaryVis.killAndErase();
                        primaryVis = null;
                    }
                    if (secondVis != null) {
                        secondVis.destroy();
                        secondVis.killAndErase();
                        secondVis = null;
                    }
                    if (action != null) {
                        primaryVis = action.primaryVisual();
                        add(primaryVis);

                        secondVis = action.secondaryVisual();
                        if (secondVis != null) {
                            add(secondVis);
                        }

                        setColor(action.indicatorColor());
                    }

                    layout();
                    needsRefresh = false;
                }

                if (!Dungeon.hero.ready) {
                    if (primaryVis != null) primaryVis.alpha(0.5f);
                    if (secondVis != null) secondVis.alpha(0.5f);
                } else {
                    if (primaryVis != null) primaryVis.alpha(1f);
                    if (secondVis != null) secondVis.alpha(1f);
                }
            }

        }

        @Override
        protected void onPointerDown() {
            if (action != null && Dungeon.hero.ready) brightnessWithColor(1.5f);
        }

        @Override
        protected void onPointerUp() {
            if (action != null && Dungeon.hero.ready) brightnessWithColor(1f);
        }

        @Override
        protected void onClick() {
            super.onClick();
            if (action != null && Dungeon.hero.ready) {
                action.doAction();
            }
        }

        @Override
        protected String hoverText() {
            String text = (action == null ? null : action.actionName());
            if (text != null){
                return Messages.titleCase(text);
            } else {
                return null;
            }
        }

        public static void setAction(StampIndicator.Action action){
            synchronized (StampIndicator.class) {
                StampIndicator.action = action;
                refresh();
            }
        }

        public static void clearAction(){
            clearAction(null);
        }

        public static void clearAction(StampIndicator.Action action){
            synchronized (StampIndicator.class) {
                if (action == null || StampIndicator.action == action) {
                    StampIndicator.action = null;
                }
            }
        }

        public static void refresh(){
            synchronized (StampIndicator.class) {
                if (instance != null) {
                    instance.needsRefresh = true;
                }
            }
        }

        public interface Action {

            String actionName();

            default int actionIcon(){
                return HeroIcon.NONE;
            }

            //usually just a static icon, unless overridden
            default Visual primaryVisual(){
                return new HeroIcon(this);
            }

            //a smaller visual on the bottom-right, usually a tiny icon or bitmap text
            default Visual secondaryVisual(){
                return null; //no second visual by default
            }

            int indicatorColor();

            void doAction();
        }
    }

    public static class StampAction extends Buff implements StampIndicator.Action{
        @Override
        public String actionName() {
            return Messages.get(this, "action_name");
        }

        @Override
        public Visual primaryVisual() {
            return new ItemSprite(new Stamp());
        }

        @Override
        public int indicatorColor() {
            return 0x660000;
        }

        @Override
        public void doAction() {
            Hero hero = Dungeon.hero;
            if(hero.belongings.weapon()!=null && hero.belongings.weapon() instanceof LadysGrace && ((LadysGrace) hero.belongings.weapon()).checkCharge()){
                hero.belongings.weapon().execute(hero,AC_STAMP);
            }
            else if(hero.belongings.secondWep()!=null && hero.belongings.secondWep() instanceof LadysGrace && ((LadysGrace) hero.belongings.secondWep()).checkCharge()){
                hero.belongings.secondWep().execute(hero,AC_STAMP);
            }
        }
    }
}
