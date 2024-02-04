package com.example.escapingbird.game;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Handler;
import android.view.Display;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;

import com.cleversolutions.ads.AdCallback;
import com.cleversolutions.ads.AdPaidCallback;
import com.cleversolutions.ads.AdStatusHandler;
import com.example.escapingbird.R;
import com.example.escapingbird.activity.GameActivity;
import com.example.escapingbird.activity.GameOverActivity;

import java.util.ArrayList;
import java.util.Random;

public class GameView extends View {
    Bitmap background, ground, bird;
    Rect rectBackground, rectGround;
    Context context;
    Handler handler;
    long UPDATE_MILLIS = 30; // 30 milliseconds
    Runnable runnable;
    Paint textPaint = new Paint();
    Paint healthPaint = new Paint();
    float TEXT_SIZE = 120;
    int points = 0; // points

    int showAdPoints = 0; //
    int lift = 2; // 2 lives
    static int dWidth, dHeight; // device width and height
    Random random; // random number
    float birdX, birdY; // turtle x and y
    float oldX; // old x
    float oldBirdX; // old bird x
    ArrayList<Spike> spikes; // array list of spikes
    ArrayList<Explosion> explosions; // array list of explosions

    final int min_points = 1;
    final int max_points = 10;

    boolean showingAd = false;
    @SuppressLint("HandlerLeak")
    public GameView(Context context) {
        super(context);
        this.context = context;

        background = BitmapFactory.decodeResource(getResources(), R.drawable.background);
        ground = BitmapFactory.decodeResource(getResources(), R.drawable.ground);
        bird = BitmapFactory.decodeResource(getResources(), R.drawable.bird);

        Display display = ((Activity) getContext()).getWindowManager().getDefaultDisplay();
        Point size = new Point();
        display.getSize(size);

        dWidth = size.x;
        dHeight = size.y;

        rectBackground = new Rect(0,0, dWidth, dHeight);
        rectGround = new Rect(0,dHeight - ground.getHeight(), dWidth, dHeight);
        handler = new Handler() {
        };

        runnable = this::invalidate; // runnable is a method that calls invalidate

        textPaint.setColor(Color.rgb(255,165,0));
        textPaint.setTextSize(TEXT_SIZE);
        textPaint.setTextAlign(Paint.Align.LEFT);
        healthPaint.setColor(Color.GREEN);

        random = new Random();

        birdX = dWidth/2 - bird.getWidth()/2;
        birdY = dHeight-ground.getHeight()- bird.getHeight();
        spikes = new ArrayList<>();
        explosions = new ArrayList<>();

        for(int i=0;i<3;i++)
        {
            Spike spike = new Spike(context);
            spikes.add(spike);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (showingAd) {
            return;
        }
        canvas.drawBitmap(background, null, rectBackground, null); // draw background
        canvas.drawBitmap(ground, null, rectGround, null); // draw ground
        canvas.drawBitmap(bird, birdX, birdY, null); // draw turtle


        for (int i = 0; i < spikes.size(); i++)
        {
            canvas.drawBitmap(spikes.get(i).getSpike(spikes.get(i).spikeFrame), spikes.get(i).spikeX, spikes.get(i).spikeY, null);
            spikes.get(i).spikeFrame++; // increase spike frame

            if (spikes.get(i).spikeFrame > 2)
            {
                spikes.get(i).spikeFrame = 0; // reset spike frame
            }

            spikes.get(i).spikeY += spikes.get(i).spikeVelocity; // increase spike velocity

            if (spikes.get(i).spikeY + spikes.get(i).getSpikeHeight() >= dHeight - ground.getHeight())
            {
                int random = new Random().nextInt((max_points - min_points) + 1) + min_points;

                points += random; // increase points
                @SuppressLint("DrawAllocation")
                Explosion explosion = new Explosion(context);
                explosion.explosionX = spikes.get(i).spikeX; // set explosion x
                explosion.explosionY = spikes.get(i).spikeY; // set explosion y
                explosions.add(explosion); // add explosion to array list
                spikes.get(i).resetPosition(); // reset spike position
            }
        } // end for loop

        for (int i = 0; i < spikes.size(); i++) {
            if (spikes.get(i).spikeX + spikes.get(i).getSpikeHeight() >= birdX
                    && spikes.get(i).spikeX <= birdX + bird.getWidth()
                    && spikes.get(i).spikeY + spikes.get(i).getSpikeWidth() >= birdY
                    && spikes.get(i).spikeY + spikes.get(i).getSpikeWidth() <= birdY + bird.getHeight()) {

                lift--; // decrease lives
                spikes.get(i).resetPosition(); // reset spike position

                // if lives are 0 (game over)
                if (lift == 0) {
                    @SuppressLint("DrawAllocation")
                    Intent intent = new Intent(context, GameOverActivity.class);
                    intent.putExtra("points", points); // send points to game over activity
                    context.startActivity(intent); // start game over activity
                    ((Activity) context).finish(); // finish current activity
                }
            }
        } // end for loop'

        for (int i=0;i<explosions.size();i++)
        {
            canvas.drawBitmap(explosions.get(i).getExplosion(explosions.get(i).explosionFrame),explosions.get(i).explosionX,explosions.get(i).explosionY,null);
            explosions.get(i).explosionFrame++; // increase explosion frame

            if (explosions.get(i).explosionFrame>3){
                explosions.remove(i); // remove explosion from array list
            }
    }
        // draw lives
        /*
        if(lift == 2)
        {
            healthPaint.setColor(Color.YELLOW); // set color to yellow
        }else
        */
        if(lift == 1)
        {
            healthPaint.setColor(Color.RED); // set color to red
        }
        canvas.drawRect(dWidth - 200,30,dWidth-200+90*lift,80, healthPaint); // draw lives
        canvas.drawText("" + points,20, TEXT_SIZE, textPaint); // draw points

        showInterstitial();

    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX(); // get touch x
        float touchY = event.getY(); // get touch y

        if (touchY >= birdY)
        { // if touch y is greater than turtle y
            int action = event.getAction(); // get action

            if(action==MotionEvent.ACTION_DOWN){
                oldX = event.getX(); // get old x
                oldBirdX = birdX; // get old turtle x
                }

            if(action == MotionEvent.ACTION_MOVE)
            { // if action is move

                float shift = oldX - touchX; // get shift
                float newTurtleX= oldBirdX - shift; // get new turtle x

                if (newTurtleX <= 0)
                {
                    birdX = 0; // set turtle x to 0
                }else if(newTurtleX >= dWidth- bird.getWidth())
                {
                    birdX= dWidth - bird.getWidth(); // set turtle x to screen width - turtle width
                }
                else {
                    birdX = newTurtleX; // set turtle x to new turtle x
                }
            }
        }
        return true;
    }

    private void  showInterstitial()
    {
       // static int showedPoints = 0;
        boolean bShowAd = false;
        int curPoint = points/500;
        if (curPoint > 0 && curPoint!=showAdPoints) {
            bShowAd = true;
            showAdPoints = curPoint;
        }

        if (!bShowAd)  {
            handler.postDelayed(runnable,UPDATE_MILLIS); // post runnable
            return;
        }
        if (points > 3000)
            UPDATE_MILLIS = 0;
        else if (points > 2500)
            UPDATE_MILLIS = 5;
        else if (points > 2000)
            UPDATE_MILLIS = 10;
        else if (points > 1500)
            UPDATE_MILLIS = 15;
        else if (points > 1000)
            UPDATE_MILLIS = 20;
        else if (points > 500)
            UPDATE_MILLIS = 25;

        AdCallback contentCallback = new AdPaidCallback() {
            @Override
            public void onShown(@NonNull AdStatusHandler adStatusHandler) {

            }

            @Override
            public void onAdRevenuePaid(@NonNull AdStatusHandler adStatusHandler) {

            }

            @Override
            public void onShowFailed(@NonNull String s) {
               // Toast.makeText(MainActivity.this, getString(R.string.no_ad_available),Toast.LENGTH_LONG).show();
                handler.postDelayed(runnable,UPDATE_MILLIS); // post runnable
                showingAd = false;
            }

            @Override
            public void onClicked() {

            }

            @Override
            public void onComplete() {

            }

            @Override
            public void onClosed() {
                handler.postDelayed(runnable,UPDATE_MILLIS); // post runnable
                showingAd = false;
            }
        };

        if (!((GameActivity) (this.context)).showInterstitial(contentCallback)) {
            handler.postDelayed(runnable,UPDATE_MILLIS);
        }else {
            showingAd = true;
        }

        /*
        if (adManager.isInterstitialReady()) {
            adManager.showInterstitial(this, contentCallback);
        }
        else {
            //  Toast.makeText(MainActivity.this, getString(R.string.no_ad_available),Toast.LENGTH_LONG).show();
            return false;
        }
        return true;

         */
    }
}
