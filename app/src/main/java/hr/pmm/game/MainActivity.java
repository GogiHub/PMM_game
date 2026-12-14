package hr.pmm.game;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import java.util.*;

public class MainActivity extends Activity {
    Game game;
    @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512); game = new Game(this); setContentView(game); }
    @Override protected void onPause(){ super.onPause(); game.music.stop(); }
    @Override protected void onResume(){ super.onResume(); if(game != null) game.music.start(); }

    static class Game extends View {
        final int cols=18, rows=27;
        final Paint paint=new Paint(3);
        final Random rand=new Random();
        final ArrayList<Point> snake=new ArrayList<>();
        final Music music=new Music();
        int dx=1,dy=0, ndx=1,ndy=0, foodX=8,foodY=9,score=0,best=0;
        boolean playing=false, dead=false, muted=false;
        long last=0, shoutUntil=0;
        float downX,downY;
        float cell, left,top;
        Game(Context c){ super(c); best=c.getSharedPreferences("pmm",0).getInt("best",0); reset(); setLayerType(View.LAYER_TYPE_SOFTWARE,null); }
        void reset(){snake.clear(); for(int i=0;i<4;i++)snake.add(new Point(5-i,13)); dx=ndx=1;dy=ndy=0;score=0;dead=false;playing=false;spawn(); invalidate();}
        void spawn(){for(int i=0;i<500;i++){int x=rand.nextInt(cols),y=rand.nextInt(rows);boolean occupied=false;for(Point q:snake)if(q.x==x&&q.y==y)occupied=true;if(!occupied){foodX=x;foodY=y;return;}}}
        void step(){dx=ndx;dy=ndy;Point head=snake.get(0);int x=head.x+dx,y=head.y+dy;
            if(x<0||x>=cols||y<0||y>=rows){finish();return;}
            boolean eat=x==foodX&&y==foodY;
            for(int i=0;i<snake.size()-(eat?0:1);i++)if(snake.get(i).x==x&&snake.get(i).y==y){finish();return;}
            snake.add(0,new Point(x,y));if(eat){score++;shoutUntil=System.currentTimeMillis()+850;music.effect();if(score>best){best=score;getContext().getSharedPreferences("pmm",0).edit().putInt("best",best).apply();}spawn();}else snake.remove(snake.size()-1);
        }
        void finish(){dead=true;playing=false;music.effect();}
        void color(int c){paint.setColor(c);paint.setStyle(Paint.Style.FILL);paint.setStrokeWidth(1);}
        void text(String s,float x,float y,int size,int c,boolean bold){color(c);paint.setTypeface(bold?Typeface.create("sans-serif",Typeface.BOLD):Typeface.create("sans-serif",Typeface.NORMAL));paint.setTextSize(size);paint.setTextAlign(Paint.Align.CENTER);drawTextCanvas.drawText(s,x,y,paint);}
        Canvas drawTextCanvas;
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);drawTextCanvas=canvas;float w=getWidth(),h=getHeight();canvas.drawColor(Color.rgb(225,246,255));
            color(Color.rgb(6,71,115));canvas.drawRect(0,0,w,topBar(h),paint);
            text("PRAVI MAJSTOR S MORA",w/2,topBar(h)*.35f,(int)(w*.052f),Color.WHITE,true);
            text("MAGARČIĆI: "+score+"     REKORD: "+best,w/2,topBar(h)*.72f,(int)(w*.043f),Color.WHITE,true);
            color(Color.rgb(15,116,168));canvas.drawRoundRect(w-62,8,w-9,51,12,12,paint);text(muted?"♪×":"♪",w-35,38,26,Color.WHITE,true);
            cell=Math.min(w/cols,(h-topBar(h)-30)/rows);left=(w-cell*cols)/2;top=topBar(h)+12;
            color(Color.rgb(183,231,248));canvas.drawRoundRect(left-3,top-3,left+cols*cell+3,top+rows*cell+3,12,12,paint);
            color(Color.rgb(205,241,252));for(int i=0;i<cols;i++)for(int j=0;j<rows;j++)if((i+j)%2==0)canvas.drawRect(left+i*cell,top+j*cell,left+(i+1)*cell,top+(j+1)*cell,paint);
            donkey(canvas,foodX,foodY);
            for(int i=snake.size()-1;i>=0;i--) shark(canvas,snake.get(i),i);
            if(System.currentTimeMillis()<shoutUntil)text("KME!",w/2,top+cell*3,(int)(w*.13f),Color.rgb(220,35,50),true);
            if(!playing){color(0xDDF7FCFF);float cy=top+rows*cell*.48f;canvas.drawRoundRect(18,cy-88,w-18,cy+91,22,22,paint);
                if(dead){text("Bravo, najeo si se",w/2,cy-25,(int)(w*.061f),Color.rgb(5,64,106),true);text("dovoljno!",w/2,cy+12,(int)(w*.071f),Color.rgb(5,64,106),true);}
                else text("PRAVI MAJSTOR S MORA",w/2,cy-20,(int)(w*.056f),Color.rgb(5,64,106),true);
                text("Dodirni za "+(dead?"novu igru":"početak"),w/2,cy+53,(int)(w*.047f),Color.rgb(7,101,155),true);
            }
            if(playing&&System.currentTimeMillis()-last>Math.max(80,190-score*4)){step();last=System.currentTimeMillis();}
            postInvalidateDelayed(30);
        }
        float topBar(float h){return Math.max(92,h*.115f);}
        void shark(Canvas c,Point q,int i){float x=left+(q.x+.5f)*cell,y=top+(q.y+.5f)*cell; c.save();c.translate(x,y);float angle=(float)Math.toDegrees(Math.atan2(i==0?dy:directionY(i),i==0?dx:directionX(i)));c.rotate(angle);
            if(i==0){color(0xff287ca9);c.drawOval(-cell*.49f,-cell*.38f,cell*.49f,cell*.38f,paint);color(Color.WHITE);c.drawOval(-cell*.08f,0,cell*.49f,cell*.29f,paint);color(0xff174a73);Path fin=new Path();fin.moveTo(-cell*.18f,-cell*.2f);fin.lineTo(-cell*.08f,-cell*.65f);fin.lineTo(cell*.16f,-cell*.23f);fin.close();c.drawPath(fin,paint);color(Color.WHITE);c.drawCircle(cell*.23f,-cell*.15f,cell*.09f,paint);color(Color.BLACK);c.drawCircle(cell*.25f,-cell*.15f,cell*.045f,paint);}
            else if(i==snake.size()-1){color(0xff1b6895);Path tail=new Path();tail.moveTo(cell*.4f,0);tail.lineTo(-cell*.43f,-cell*.43f);tail.lineTo(-cell*.26f,0);tail.lineTo(-cell*.43f,cell*.43f);tail.close();c.drawPath(tail,paint);}
            else{color(0xff287ca9);c.drawRoundRect(-cell*.56f,-cell*.37f,cell*.56f,cell*.37f,cell*.15f,cell*.15f,paint);color(Color.WHITE);c.drawRoundRect(-cell*.5f,cell*.12f,cell*.5f,cell*.36f,cell*.1f,cell*.1f,paint);if(i%3==0){color(0xff155781);Path fin=new Path();fin.moveTo(-cell*.25f,-cell*.27f);fin.lineTo(0,-cell*.59f);fin.lineTo(cell*.24f,-cell*.27f);fin.close();c.drawPath(fin,paint);}}
            c.restore();}
        int directionX(int i){Point a=snake.get(Math.max(0,i-1)),b=snake.get(i);return a.x-b.x;}
        int directionY(int i){Point a=snake.get(Math.max(0,i-1)),b=snake.get(i);return a.y-b.y;}
        void donkey(Canvas c,int gx,int gy){float x=left+(gx+.5f)*cell,y=top+(gy+.5f)*cell;c.save();c.translate(x,y);color(0xff555b65);c.drawOval(-cell*.4f,-cell*.28f,cell*.4f,cell*.39f,paint);c.drawOval(-cell*.38f,-cell*.67f,-cell*.13f,-cell*.13f,paint);c.drawOval(cell*.13f,-cell*.67f,cell*.38f,-cell*.13f,paint);color(0xffd4d8dc);c.drawOval(-cell*.2f,cell*.05f,cell*.2f,cell*.35f,paint);color(Color.WHITE);c.drawCircle(-cell*.17f,-cell*.08f,cell*.085f,paint);c.drawCircle(cell*.17f,-cell*.08f,cell*.085f,paint);color(Color.BLACK);c.drawCircle(-cell*.17f,-cell*.08f,cell*.04f,paint);c.drawCircle(cell*.17f,-cell*.08f,cell*.04f,paint);color(0xffe63445);c.drawRect(-cell*.39f,cell*.32f,cell*.39f,cell*.45f,paint);color(0xff1868cb);c.drawRect(0,cell*.32f,cell*.39f,cell*.45f,paint);c.restore();}
        @Override public boolean onTouchEvent(android.view.MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}if(e.getAction()==MotionEvent.ACTION_UP){float x=e.getX()-downX,y=e.getY()-downY;if(downX>getWidth()-75&&downY<65){muted=!muted;music.enabled=!muted;return true;}if(!playing){if(dead)reset();playing=true;last=System.currentTimeMillis();return true;}if(Math.max(Math.abs(x),Math.abs(y))>25){int tx=Math.abs(x)>Math.abs(y)?(x>0?1:-1):0;int ty=tx==0?(y>0?1:-1):0;if(tx!=-dx||ty!=-dy){ndx=tx;ndy=ty;}}return true;}return true;}
    }
    static class Music {
        volatile boolean running=false,enabled=true;Thread thread;
        void start(){if(running)return;running=true;thread=new Thread(()->{int[] notes={110,110,117,110,110,117,123,117,110,98};int k=0;while(running){if(enabled)tone(notes[k++%notes.length],260,0.075);else try{Thread.sleep(250);}catch(Exception ignored){}}});thread.setDaemon(true);thread.start();}
        void stop(){running=false;}
        void effect(){new Thread(()->tone(330,130,.12)).start();}
        static void tone(int hz,int ms,double vol){int rate=22050,n=rate*ms/1000;short[] data=new short[n];for(int i=0;i<n;i++){double env=Math.min(1.,(n-i)/(rate*.04));data[i]=(short)(Math.sin(2*Math.PI*hz*i/rate)*32767*vol*env);}try{AudioTrack t=new AudioTrack(AudioManager.STREAM_MUSIC,rate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,n*2,AudioTrack.MODE_STATIC);t.write(data,0,n);t.play();Thread.sleep(ms+15);t.stop();t.release();}catch(Exception ignored){}}
    }
}
