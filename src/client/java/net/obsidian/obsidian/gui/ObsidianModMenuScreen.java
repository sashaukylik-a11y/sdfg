package net.obsidian.obsidian.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.obsidian.obsidian.ObsidianState;
import org.lwjgl.glfw.GLFW;

public class ObsidianModMenuScreen extends Screen {

    private static final int BG       = 0xFFdce9f7;
    private static final int BG_HDR_T = 0xFF4d9ce0;
    private static final int BG_HDR_B = 0xFF2a6db5;
    private static final int BG_ROW   = 0xFFdce9f7;
    private static final int BG_HOV   = 0xFFc8dff5;
    private static final int BG_ALT   = 0xFFe8f2fc;
    private static final int BORDER   = 0xFF7aa8d4;
    private static final int SEP      = 0xFFb8d4ec;
    private static final int SHADOW   = 0x44000000;
    private static final int C_TITLE  = 0xFFffffff;
    private static final int C_TEXT   = 0xFF1a3a6a;
    private static final int C_DIM    = 0xFF5580aa;
    private static final int C_ON     = 0xFF005500;
    private static final int C_OFF    = 0xFF883333;
    private static final int C_CHK_BD = 0xFF7aa8d4;
    private static final int C_CHK_ON = 0xFF2a6db5;

    private static final int PW    = 240;
    private static final int PAD   = 10;
    private static final int HDR_H = 28;
    private static final int ROW_H = 22;
    private static final int GAP   = 1;
    private static final int CHECK = 13;

    private int px, py, ph;
    private int rowShieldY, rowDurabilityY, rowExpY;

    public ObsidianModMenuScreen() { super(Text.literal("Obsidian")); }

    private int calcH() { return HDR_H+1+3*(ROW_H+GAP)+4; }

    @Override protected void init() { super.init(); }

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
        ctx.drawTextWithShadow(textRenderer,Text.literal("Obsidian Mod"),
                px+PAD,py+(HDR_H-textRenderer.fontHeight)/2,C_TITLE);
        // close btn
        int cbx=px+PW-18, cby=py+(HDR_H-14)/2;
        ctx.fill(cbx,cby,cbx+14,cby+14,0xFFcc3333);
        ctx.fill(cbx,cby,cbx+14,cby+1,0x44ffffff);
        ctx.drawTextWithShadow(textRenderer,Text.literal("×"),cbx+4,cby+2,0xFFffffff);
        ctx.fill(px,py+HDR_H,px+PW,py+HDR_H+1,BORDER);

        int cy=py+HDR_H+1;
        rowShieldY=cy;
        drawRow(ctx,px,cy,PW,mx,my,ObsidianState.isShieldStatusEnabled(),"Shield Status",0); cy+=ROW_H+GAP;
        rowDurabilityY=cy;
        drawRow(ctx,px,cy,PW,mx,my,ObsidianState.isDurabilityEnabled(),"Durability Tooltip",1); cy+=ROW_H+GAP;
        rowExpY=cy;
        drawRow(ctx,px,cy,PW,mx,my,ObsidianState.isAlmostAutoExpEnabled(),"Auto Exp",2);
        super.render(ctx,mx,my,delta);
    }

    private void drawRow(DrawContext ctx,int rx,int ry,int rw,int mx,int my,boolean on,String label,int idx) {
        boolean h=hov(mx,my,rx,ry,rw,ROW_H);
        ctx.fill(rx,ry,rx+rw,ry+ROW_H,h?BG_HOV:(idx%2==0?BG_ALT:BG_ROW));
        ctx.fill(rx,ry+ROW_H-1,rx+rw,ry+ROW_H,SEP);
        int cx2=rx+PAD, cy2=ry+(ROW_H-CHECK)/2;
        ctx.fill(cx2,cy2,cx2+CHECK,cy2+CHECK,0xFFffffff);
        brd(ctx,cx2,cy2,CHECK,CHECK,C_CHK_BD);
        ctx.fill(cx2+1,cy2+1,cx2+CHECK-1,cy2+2,0x22000000);
        if (on) {
            ctx.fill(cx2+2,cy2+2,cx2+CHECK-2,cy2+CHECK-2,C_CHK_ON);
            ctx.fill(cx2+3,cy2+6,cx2+5,cy2+CHECK-2,0xFFffffff);
            ctx.fill(cx2+4,cy2+4,cx2+CHECK-2,cy2+7,0xFFffffff);
        }
        ctx.drawTextWithShadow(textRenderer,Text.literal(label),
                rx+PAD+CHECK+6,ry+(ROW_H-textRenderer.fontHeight)/2,C_TEXT);
        String tag=on?"● Вкл":"○ Выкл";
        ctx.drawTextWithShadow(textRenderer,Text.literal(tag),
                rx+rw-PAD-textRenderer.getWidth(tag),ry+(ROW_H-textRenderer.fontHeight)/2,on?C_ON:C_OFF);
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
        if (hov(mx,my,px,rowShieldY,PW,ROW_H))    { ObsidianState.setShieldStatusEnabled(!ObsidianState.isShieldStatusEnabled()); return true; }
        if (hov(mx,my,px,rowDurabilityY,PW,ROW_H)){ ObsidianState.setDurabilityEnabled(!ObsidianState.isDurabilityEnabled()); return true; }
        if (hov(mx,my,px,rowExpY,PW,ROW_H))       { ObsidianState.setAlmostAutoExpEnabled(!ObsidianState.isAlmostAutoExpEnabled()); return true; }
        return super.mouseClicked(click,doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (input.key()==GLFW.GLFW_KEY_ESCAPE) { if (client!=null) client.setScreen(null); return true; }
        return super.keyPressed(input);
    }
    @Override public boolean shouldPause() { return false; }
}
