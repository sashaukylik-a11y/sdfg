package net.obsidian.obsidian.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.obsidian.obsidian.AutoAttackState;
import net.obsidian.obsidian.BetterChatState;
import org.lwjgl.glfw.GLFW;

public class AutoAttackScreen extends Screen {

    private static final int BG       = 0xFFdce9f7;
    private static final int BG_HDR_T = 0xFF4d9ce0;
    private static final int BG_HDR_B = 0xFF2a6db5;
    private static final int BG_ROW   = 0xFFdce9f7;
    private static final int BG_HOV   = 0xFFc8dff5;
    private static final int BG_ALT   = 0xFFe8f2fc;
    private static final int BG_SECT  = 0xFF3a7fd0;
    private static final int BG_BTN   = 0xFFcfe3f7;
    private static final int BG_BTN_H = 0xFFb8d4ec;
    private static final int BG_BIND  = 0xFFe8ffe8;
    private static final int BORDER   = 0xFF7aa8d4;
    private static final int BORDER_G = 0xFF44aa44;
    private static final int SEP      = 0xFFb8d4ec;
    private static final int SHADOW   = 0x44000000;
    private static final int C_TITLE  = 0xFFffffff;
    private static final int C_TEXT   = 0xFF1a3a6a;
    private static final int C_DIM    = 0xFF5580aa;
    private static final int C_ON     = 0xFF005500;
    private static final int C_OFF    = 0xFF883333;
    private static final int C_BLUE   = 0xFF005080;
    private static final int C_SECT   = 0xFFffffff;
    private static final int C_CHK_BD = 0xFF7aa8d4;
    private static final int C_CHK_ON = 0xFF2a6db5;
    private static final int TRACK_BG = 0xFFb8d4ec;
    private static final int TRACK_BD = 0xFF7aa8d4;
    private static final int FILL_C   = 0xFF2a6db5;
    private static final int HANDLE   = 0xFFffffff;

    private static final int PW     = 270;
    private static final int PAD    = 10;
    private static final int HDR_H  = 28;
    private static final int ROW_H  = 22;
    private static final int GAP    = 1;
    private static final int SECT_H = 16;
    private static final int BTN_H  = 18;
    private static final int CHECK  = 13;
    private static final int FH     = 14;

    private int px, py, ph;
    private int aaToggleY, aaCritY, aaSilentY, aaBindY, aaMenuKeyY;
    private boolean editBind=false, editMenuKey=false;
    private TextFieldWidget bindField, menuKeyField;
    private int rowIdx=0;

    public AutoAttackScreen() { super(Text.literal("Auto Attack")); }

    private int calcH() {
        return HDR_H+1+SECT_H+5*(ROW_H+GAP)+4;
    }

    @Override protected void init() { super.init(); rebuildFields(); }

    private void rebuildFields() {
        if (bindField!=null)    { remove(bindField);    bindField=null; }
        if (menuKeyField!=null) { remove(menuKeyField); menuKeyField=null; }
        ph=calcH(); px=(width-PW)/2; py=(height-ph)/2;
        if (editBind) {
            int fy=py+HDR_H+1+SECT_H+3*(ROW_H+GAP)+(ROW_H-FH)/2;
            bindField=new TextFieldWidget(textRenderer,px+PAD+CHECK+6,fy,PW-PAD*2-CHECK-6,FH,Text.empty());
            bindField.setMaxLength(32); bindField.setFocused(true);
            bindField.setPlaceholder(Text.literal("ALT+I, Z, CTRL+SHIFT..."));
            addDrawableChild(bindField);
        }
        if (editMenuKey) {
            int fy=py+HDR_H+1+SECT_H+4*(ROW_H+GAP)+(ROW_H-FH)/2;
            menuKeyField=new TextFieldWidget(textRenderer,px+PAD+CHECK+6,fy,PW-PAD*2-CHECK-6,FH,Text.empty());
            menuKeyField.setMaxLength(32); menuKeyField.setFocused(true);
            menuKeyField.setPlaceholder(Text.literal("L, ALT+A ..."));
            addDrawableChild(menuKeyField);
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        ph=calcH(); px=(width-PW)/2; py=(height-ph)/2;
        ctx.fill(px+3,py+3,px+PW+3,py+ph+3,SHADOW);
        ctx.fill(px,py,px+PW,py+ph,BG);
        ctx.fill(px,py,px+PW,py+HDR_H/2,BG_HDR_T);
        ctx.fill(px,py+HDR_H/2,px+PW,py+HDR_H,BG_HDR_B);
        ctx.fill(px+1,py+1,px+PW-1,py+2,0x44ffffff);
        brd(ctx,px,py,PW,ph,BORDER);
        brd(ctx,px+1,py+1,PW-2,ph-2,0x33ffffff);
        ctx.drawTextWithShadow(textRenderer,Text.literal("Auto Attack"),
                px+PAD,py+(HDR_H-textRenderer.fontHeight)/2,C_TITLE);
        int cbx=px+PW-18,cby=py+(HDR_H-14)/2;
        ctx.fill(cbx,cby,cbx+14,cby+14,0xFFcc3333);
        ctx.fill(cbx,cby,cbx+14,cby+1,0x44ffffff);
        ctx.drawTextWithShadow(textRenderer,Text.literal("×"),cbx+4,cby+2,0xFFffffff);
        ctx.fill(px,py+HDR_H,px+PW,py+HDR_H+1,BORDER);

        int cy=py+HDR_H+1;
        rowIdx=0;

        drawSectHdr(ctx,px,cy,PW,"Auto Attack"); cy+=SECT_H;

        boolean aaOn=BetterChatState.isAutoAttackEnabled();
        aaToggleY=cy;
        drawCheckRow(ctx,px,cy,PW,mx,my,aaOn,"Auto Attack",rowIdx++); cy+=ROW_H+GAP;

        aaCritY=cy;
        drawCheckRow(ctx,px,cy,PW,mx,my,AutoAttackState.isOnlyCrit(),"Only Crit",rowIdx++); cy+=ROW_H+GAP;

        aaSilentY=cy;
        drawCheckRow(ctx,px,cy,PW,mx,my,AutoAttackState.isSilentHud(),"Silent HUD",rowIdx++); cy+=ROW_H+GAP;

        aaBindY=cy;
        if (editBind) {
            ctx.fill(px,cy,px+PW,cy+ROW_H,BG_BIND);
            brd(ctx,px,cy,PW,ROW_H,BORDER_G);
            ctx.drawTextWithShadow(textRenderer,Text.literal("ENTER = принять  •  ESC = отмена"),
                    px+PAD,cy+(ROW_H-textRenderer.fontHeight)/2,C_ON);
        } else {
            boolean h=hov(mx,my,px,cy,PW,ROW_H);
            ctx.fill(px,cy,px+PW,cy+ROW_H,h?BG_HOV:(rowIdx%2==0?BG_ALT:BG_ROW));
            ctx.fill(px,cy+ROW_H-1,px+PW,cy+ROW_H,SEP);
            ctx.drawTextWithShadow(textRenderer,Text.literal("Клавиша удара:"),
                    px+PAD,cy+(ROW_H-textRenderer.fontHeight)/2,C_DIM);
            ctx.drawTextWithShadow(textRenderer,Text.literal(AutoAttackState.getBindLabel()),
                    px+PAD+textRenderer.getWidth("Клавиша удара:")+4,cy+(ROW_H-textRenderer.fontHeight)/2,C_BLUE);
            drawXpBtn(ctx,px+PW-PAD-30,cy+(ROW_H-BTN_H)/2,30,BTN_H,"изм.",mx,my);
        }
        rowIdx++; cy+=ROW_H+GAP;

        aaMenuKeyY=cy;
        if (editMenuKey) {
            ctx.fill(px,cy,px+PW,cy+ROW_H,BG_BIND);
            brd(ctx,px,cy,PW,ROW_H,BORDER_G);
            ctx.drawTextWithShadow(textRenderer,Text.literal("ENTER = принять  •  ESC = отмена"),
                    px+PAD,cy+(ROW_H-textRenderer.fontHeight)/2,C_ON);
        } else {
            boolean h=hov(mx,my,px,cy,PW,ROW_H);
            ctx.fill(px,cy,px+PW,cy+ROW_H,h?BG_HOV:(rowIdx%2==0?BG_ALT:BG_ROW));
            ctx.fill(px,cy+ROW_H-1,px+PW,cy+ROW_H,SEP);
            ctx.drawTextWithShadow(textRenderer,Text.literal("Клавиша меню:"),
                    px+PAD,cy+(ROW_H-textRenderer.fontHeight)/2,C_DIM);
            ctx.drawTextWithShadow(textRenderer,Text.literal(AutoAttackState.getMenuKeyLabel()),
                    px+PAD+textRenderer.getWidth("Клавиша меню:")+4,cy+(ROW_H-textRenderer.fontHeight)/2,C_BLUE);
            drawXpBtn(ctx,px+PW-PAD-30,cy+(ROW_H-BTN_H)/2,30,BTN_H,"изм.",mx,my);
        }

        super.render(ctx,mx,my,delta);
    }

    private void drawSectHdr(DrawContext ctx,int x,int y,int w,String label) {
        ctx.fill(x,y,x+w,y+SECT_H/2,BG_HDR_T);
        ctx.fill(x,y+SECT_H/2,x+w,y+SECT_H,BG_SECT);
        ctx.fill(x,y+SECT_H-1,x+w,y+SECT_H,BORDER);
        ctx.fill(x+1,y+1,x+2,y+SECT_H-1,0x33ffffff);
        ctx.drawTextWithShadow(textRenderer,Text.literal(label),
                x+PAD,y+(SECT_H-textRenderer.fontHeight)/2,C_SECT);
    }

    private void drawCheckRow(DrawContext ctx,int rx,int ry,int rw,int mx,int my,
                               boolean on,String label,int idx) {
        boolean h=hov(mx,my,rx,ry,rw,ROW_H);
        ctx.fill(rx,ry,rx+rw,ry+ROW_H,h?BG_HOV:(idx%2==0?BG_ALT:BG_ROW));
        ctx.fill(rx,ry+ROW_H-1,rx+rw,ry+ROW_H,SEP);
        int chkX=rx+PAD, chkY=ry+(ROW_H-CHECK)/2;
        ctx.fill(chkX,chkY,chkX+CHECK,chkY+CHECK,0xFFffffff);
        brd(ctx,chkX,chkY,CHECK,CHECK,C_CHK_BD);
        ctx.fill(chkX+1,chkY+1,chkX+CHECK-1,chkY+2,0x22000000);
        if (on) {
            ctx.fill(chkX+2,chkY+2,chkX+CHECK-2,chkY+CHECK-2,C_CHK_ON);
            ctx.fill(chkX+3,chkY+6,chkX+5,chkY+CHECK-2,0xFFffffff);
            ctx.fill(chkX+4,chkY+4,chkX+CHECK-2,chkY+7,0xFFffffff);
        }
        ctx.drawTextWithShadow(textRenderer,Text.literal(label),
                rx+PAD+CHECK+6,ry+(ROW_H-textRenderer.fontHeight)/2,on?C_TEXT:C_DIM);
        String tag=on?"● Вкл":"○ Выкл";
        ctx.drawTextWithShadow(textRenderer,Text.literal(tag),
                rx+rw-PAD-textRenderer.getWidth(tag),ry+(ROW_H-textRenderer.fontHeight)/2,on?C_ON:C_OFF);
    }

    private void drawXpBtn(DrawContext ctx,int x,int y,int w,int h,String label,int mx,int my) {
        boolean hv=hov(mx,my,x,y,w,h);
        ctx.fill(x,y,x+w,y+h,hv?BG_BTN_H:BG_BTN);
        ctx.fill(x,y,x+w,y+1,0x44ffffff);
        ctx.fill(x,y+h-1,x+w,y+h,0x22000000);
        brd(ctx,x,y,w,h,BORDER);
        ctx.drawTextWithShadow(textRenderer,Text.literal(label),
                x+(w-textRenderer.getWidth(label))/2,y+(h-textRenderer.fontHeight)/2,C_TEXT);
    }

    private void brd(DrawContext ctx,int x,int y,int w,int h,int c) {
        ctx.fill(x,y,x+w,y+1,c); ctx.fill(x,y+h-1,x+w,y+h,c);
        ctx.fill(x,y,x+1,y+h,c); ctx.fill(x+w-1,y,x+w,y+h,c);
    }
    private boolean hov(int mx,int my,int rx,int ry,int rw,int rh) {
        return mx>=rx&&mx<rx+rw&&my>=ry&&my<ry+rh;
    }

    @Override
    public boolean mouseClicked(Click click,boolean doubled) {
        int mx=(int)click.x(),my=(int)click.y();
        int cbx=px+PW-18,cby=py+(HDR_H-14)/2;
        if (hov(mx,my,cbx,cby,14,14)) { if (client!=null) client.setScreen(null); return true; }
        if (editBind||editMenuKey) return true;
        if (hov(mx,my,px,aaToggleY,PW,ROW_H)) { BetterChatState.toggleAutoAttack(); return true; }
        if (hov(mx,my,px,aaCritY,PW,ROW_H))   { AutoAttackState.setOnlyCrit(!AutoAttackState.isOnlyCrit()); return true; }
        if (hov(mx,my,px,aaSilentY,PW,ROW_H)) { AutoAttackState.setSilentHud(!AutoAttackState.isSilentHud()); return true; }
        if (hov(mx,my,px,aaBindY,PW,ROW_H))   { editBind=true; clearChildren(); rebuildFields(); return true; }
        if (hov(mx,my,px,aaMenuKeyY,PW,ROW_H)){ editMenuKey=true; clearChildren(); rebuildFields(); return true; }
        return super.mouseClicked(click,doubled);
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (editBind&&bindField!=null)      return bindField.charTyped(input);
        if (editMenuKey&&menuKeyField!=null) return menuKeyField.charTyped(input);
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key=input.key();
        if (editBind) {
            if (key==GLFW.GLFW_KEY_ESCAPE) { editBind=false; clearChildren(); rebuildFields(); return true; }
            if (key==GLFW.GLFW_KEY_ENTER) {
                String t=bindField!=null?bindField.getText().trim():"";
                if (!t.isEmpty()) AutoAttackState.setBindFromString(t);
                editBind=false; clearChildren(); rebuildFields(); return true;
            }
            if (key==GLFW.GLFW_KEY_BACKSPACE&&bindField!=null) { bindField.keyPressed(input); return true; }
            if (bindField!=null) bindField.keyPressed(input); return true;
        }
        if (editMenuKey) {
            if (key==GLFW.GLFW_KEY_ESCAPE) { editMenuKey=false; clearChildren(); rebuildFields(); return true; }
            if (key==GLFW.GLFW_KEY_ENTER) {
                String t=menuKeyField!=null?menuKeyField.getText().trim():"";
                if (!t.isEmpty()) AutoAttackState.setMenuKeyFromString(t);
                editMenuKey=false; clearChildren(); rebuildFields(); return true;
            }
            if (key==GLFW.GLFW_KEY_BACKSPACE&&menuKeyField!=null) { menuKeyField.keyPressed(input); return true; }
            if (menuKeyField!=null) menuKeyField.keyPressed(input); return true;
        }
        if (key==GLFW.GLFW_KEY_ESCAPE) { if (client!=null) client.setScreen(null); return true; }
        return super.keyPressed(input);
    }
    @Override public boolean shouldPause() { return false; }
}
