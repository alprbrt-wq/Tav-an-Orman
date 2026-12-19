package com.tavsanorman.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import kotlin.math.max
import kotlin.math.min
import kotlin.math.abs

class GameView(context: Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val sound = SoundFX()
    private var level = 0
    private var x = 90f
    private var y = 0f
    private var vy = 0f
    private var camera = 0f
    private var score = 0
    private var lives = 3
    private var collected = mutableSetOf<Int>()
    private var dead = false
    private var won = false
    private var last = 0L
    private var left = false
    private var right = false
    private var jump = false
    private var grounded = false
    private val gravity = 1900f

    private fun color(c: Int) { p.color=c; p.style=Paint.Style.FILL }
    private fun rect(c:Canvas,l:Float,t:Float,r:Float,b:Float,col:Int,rad:Float=0f) { color(col); if(rad>0)c.drawRoundRect(l,t,r,b,rad,rad,p) else c.drawRect(l,t,r,b,p) }
    private fun circle(c:Canvas,x:Float,y:Float,r:Float,col:Int) { color(col); c.drawCircle(x,y,r,p) }
    private fun label(c:Canvas,s:String,x:Float,y:Float,size:Float,col:Int=0xff173b2b.toInt()) { color(col);p.textSize=size;p.typeface=android.graphics.Typeface.DEFAULT_BOLD;c.drawText(s,x,y,p) }

    override fun onDraw(c:Canvas) {
        super.onDraw(c)
        val w=width.toFloat(); val h=height.toFloat()
        if(w<=0||h<=0)return
        val now=System.nanoTime()
        val dt=if(last==0L)0f else min(.035f,(now-last)/1_000_000_000f)
        last=now
        if(!dead&&!won) update(dt,w,h)
        drawScene(c,w,h)
        postInvalidateOnAnimation()
    }

    private fun update(dt:Float,w:Float,h:Float) {
        val lv=Levels.all[level]
        if(left)x-=310f*dt
        if(right)x+=310f*dt
        x=max(20f,min(lv.length-45f,x))
        if(jump&&grounded){vy=-720f;grounded=false;sound.jump()}
        jump=false
        val oldBottom=y+54f
        vy+=1900f*dt
        y+=vy*dt
        grounded=false
        val ground=h*.82f
        if(y+54f>=ground){y=ground-54f;vy=0f;grounded=true}
        lv.platforms.forEach { pl ->
            val py=h*pl.y
            if(x+25>pl.x&&x-20<pl.x+pl.width&&oldBottom<=py+12&&y+54>=py&&vy>=0){y=py-54f;vy=0f;grounded=true}
        }
        camera=max(0f,min(lv.length-w,x-w*.35f))
        lv.carrots.forEachIndexed { i,cx ->
            if(i !in collected&&abs(x-cx)<42f&&abs((y+25f)-h*.74f)<h*.30f){collected.add(i);score+=10;sound.collect()}
        }
        if(lv.enemies.any{abs(x-it)<38f&&y+50>ground-20}){
            lives--;sound.hit();x=max(70f,x-180f);vy=-300f
            if(lives<=0)dead=true
        }
        if(x>=lv.length-90f){
            if(level<Levels.all.lastIndex){level++;x=65f;y=0f;camera=0f;collected.clear();sound.win()}else won=true
        }
    }

    private fun drawScene(c:Canvas,w:Float,h:Float) {
        c.drawColor(0xff9adcf4.toInt())
        for(i in -1..5){val hx=i*260f-(camera*.22f%260f);circle(c,hx,h*.78f,180f,0xff80c77b.toInt());circle(c,hx+100,h*.79f,135f,0xff65b96e.toInt())}
        for(i in 0..5){val cx=(i*260f-camera*.12f)%(w+260f);circle(c,cx,h*.16f,28f,0xffffffff.toInt());circle(c,cx+28,h*.15f,36f,0xffffffff.toInt());circle(c,cx+58,h*.17f,25f,0xffffffff.toInt())}
        val lv=Levels.all[level]
        rect(c,0f,h*.82f,w,h,0xff8a542d.toInt());rect(c,0f,h*.82f,w,h*.82f+13f,0xff48a83f.toInt())
        lv.platforms.forEach{pl->val px=pl.x-camera;if(px+pl.width>-20&&px<w+20){rect(c,px,h*pl.y,px+pl.width,h*pl.y+18,0xff4ba943.toInt(),7f);rect(c,px,h*pl.y+18,px+pl.width,h*pl.y+31,0xff8b633b.toInt(),4f)}}
        lv.carrots.forEachIndexed{i,cx->if(i !in collected){val q=cx-camera;circle(c,q,h*.72f,10f,0xffff8c24.toInt());rect(c,q-3,h*.72f-21,q+3,h*.72f-7,0xff299b45.toInt(),3f);rect(c,q-7,h*.72f-5,q+7,h*.72f+11,0xffffa32b.toInt(),5f)}}
        lv.enemies.forEach{ex->val q=ex-camera;circle(c,q,h*.79f,19f,0xff9b3941.toInt());circle(c,q-7,h*.77f,4f,0xffffffff.toInt());circle(c,q+7,h*.77f,4f,0xffffffff.toInt());circle(c,q-7,h*.77f,2f,0xff222222.toInt());circle(c,q+7,h*.77f,2f,0xff222222.toInt())}
        val fx=lv.length-camera;rect(c,fx,h*.52f,fx+7,h*.82f,0xff5c432b.toInt());rect(c,fx+7,h*.52f,fx+65,h*.62f,0xffed4c48.toInt())
        val rx=x-camera;circle(c,rx,h*.82f-27,23f,0xfff5f2e9.toInt());circle(c,rx-12,h*.82f-58,8f,0xfff5f2e9.toInt());circle(c,rx+8,h*.82f-61,8f,0xfff5f2e9.toInt());circle(c,rx+8,h*.82f-31,3f,0xff242424.toInt());circle(c,rx+17,h*.82f-22,4f,0xffef8d9b.toInt())
        rect(c,12f,12f,260f,54f,0xddffffff.toInt(),14f);label(c,"Havuç: $score   Can: $lives",25f,41f,20f);label(c,"${level+1}/3  ${lv.name}",w*.55f,38f,19f)
        drawControls(c,w,h)
        if(dead||won){rect(c,w*.18f,h*.2f,w*.82f,h*.78f,0xeeffffff.toInt(),24f);label(c,if(won)"TEBRİKLER! ORMANI KURTARDIN!" else "OYUN BİTTİ",w*.25f,h*.39f,26f);label(c,"Skor: $score",w*.40f,h*.49f,24f);label(c,"Yeniden başlamak için ekrana dokun",w*.27f,h*.61f,18f)}
    }

    private fun drawControls(c:Canvas,w:Float,h:Float){
        circle(c,75f,h-70f,48f,0x88666666.toInt());circle(c,190f,h-70f,48f,0x88666666.toInt());circle(c,w-85f,h-70f,54f,0x8870a9e8.toInt())
        label(c,"◀",56f,h-58f,35f,0xffffffff.toInt());label(c,"▶",171f,h-58f,35f,0xffffffff.toInt());label(c,"↑",w-99f,h-55f,38f,0xffffffff.toInt())
    }

    override fun onTouchEvent(e:MotionEvent):Boolean{
        val w=width.toFloat();val h=height.toFloat()
        if(e.action==MotionEvent.ACTION_DOWN&&(dead||won)){level=0;x=90f;y=0f;vy=0f;score=0;lives=3;collected.clear();dead=false;won=false;return true}
        when(e.action){
            MotionEvent.ACTION_DOWN,MotionEvent.ACTION_POINTER_DOWN,MotionEvent.ACTION_MOVE->{left=false;right=false;jump=false;for(i in 0 until e.pointerCount){val tx=e.getX(i);val ty=e.getY(i);if(ty>h-145f){if(tx<135f)left=true else if(tx<260f)right=true else if(tx>w-170f)jump=true}}}
            MotionEvent.ACTION_UP,MotionEvent.ACTION_POINTER_UP,MotionEvent.ACTION_CANCEL->{left=false;right=false}
        }
        return true
    }
    override fun onDetachedFromWindow(){super.onDetachedFromWindow();sound.release()}
}
