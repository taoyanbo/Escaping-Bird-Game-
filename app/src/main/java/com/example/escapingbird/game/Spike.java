package com.example.escapingbird.game;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import com.example.escapingbird.R;

import java.util.Random;

public class Spike {
    Bitmap[] spike = new Bitmap[3];
    int spikeFrame = 0;
    int spikeX, spikeY, spikeVelocity;
    Random random;

    public Spike(Context context){
        // Spike
        spike[0] = BitmapFactory.decodeResource(context.getResources(), R.drawable.spike0); // spike 0
        spike[1] = BitmapFactory.decodeResource(context.getResources(), R.drawable.spike1); // spike 1
        spike[2] = BitmapFactory.decodeResource(context.getResources(), R.drawable.spike2); // spike 2
        random = new Random();
        resetPosition(); // reset position
    }
    public Bitmap getSpike(int spikeFrame){
        return spike[spikeFrame];
    }
    public int getSpikeWidth(){
        return spike[0].getWidth();
    }
    public int getSpikeHeight(){
        return spike[0].getHeight();
    }

    public void resetPosition() {
        spikeX = random.nextInt(GameView.dWidth - getSpikeWidth());
        spikeY = -200 + random.nextInt(600) *- 1; // random number between -200 and -800 (negative) to move up the screen
        spikeVelocity = 20 + random.nextInt(16); // random number between 35 and 50 (positive) to move down the screen
    }

}
