package com.freeapp.cashbird;

import android.content.Context;
import android.os.Build;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class Game_Logic {

    MainActivity main ;

    private int myCoins;
    private int lines = 1;
    private int bet;
    private int jackpot;
    private int prize = 0;
    private boolean hasWon = false;

    private Context context;

    private int[] slots = {1, 2, 3};

    static int jackpotWinCount = 0;

    DeluxeSlotActivity slotActivity ;
    SecureRandom secureRandom = null;

    public static int generateRandomNumber(SecureRandom secureRandom, int min, int max) {
        return secureRandom.nextInt(max - min + 1) + min;
    }
    public int getRandomInt() {
        return (int) (Math.random() * 7 + 1);
    }

    public int getPosition(int i) {
        return slots[i] + 5;
    }



    public int getSpinResults() {
       // prize = 0;
        int spin = 0;

        if (secureRandom == null) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    secureRandom = SecureRandom.getInstanceStrong();
                } else {
                    secureRandom = new SecureRandom();
                    secureRandom.setSeed(System.currentTimeMillis());
                }
            } catch (NoSuchAlgorithmException e) {
                // Handle exception appropriately
                e.printStackTrace();
                return 0;
            }
        }

        for (int i = 0; i < slots.length; i++) {
        	slots[i] = generateRandomNumber(secureRandom, 1, 7);//getRandomInt();
        }
        

        if (slots[0] == 7 && slots[1] == 7 && slots[2] == 7) {
            //
            jackpotWinCount++;
            if (jackpotWinCount %9 == 0) {

            }else {
                for (int i = 0; i < slots.length; i++) {
                    slots[i] =  generateRandomNumber(secureRandom, 1, 7);//getRandomInt();
                }
            }

            if (jackpotWinCount == 1000 )  jackpotWinCount = 0;
            slotActivity.saveJackpotWinCount(jackpotWinCount);
        }
        //here to send result to server..

        //myCoins -= bet;
        //jackpot += bet;

        if (slots[0] == 7 || slots[1] == 7 || slots[2] == 7) {
            hasWon = true;
            int i = 0;
            for (int a : slots) {
                if (a == 7) i++;
            }

            switch (i) {
                case 1:
                    //prize = bet * 25/10;
                    spin=1;
                    break;
                case 2:
                    spin=2;
                    prize = bet * 5;
                    break;
                case 3:
                    spin =3;
                    if (jackpot<0)
                        prize = -jackpot;
                    prize = jackpot;


                    break;
            }
           // myCoins += prize;
          //  jackpot -= prize;
        } else if (slots[0] == slots[1] && slots[1] == slots[2]) {
            hasWon = true;
            spin = 4;
            //prize = bet * 75/10;
            //myCoins += prize;
            //jackpot -= prize;


        } else {
           // myCoins -= bet;
          //  jackpot += bet;
            spin = 0;
        }

        return (spin);
    }


    //Setters
    public void setMyCoins(int myCoins) {
        this.myCoins = myCoins;
    }

    public void setBet(int bet) {
        this.bet = bet;
    }

    public void setJackpot(int jackpot) {
        this.jackpot = jackpot;
    }

    public void setLines(int lines) {
        this.lines = lines;
    }

    public void betUp() {
        if (bet < 100) {
            bet += 10;
            //myCoins -= 5;
        }
    }

    public void betDown() {
        if (bet > 10) {
            bet -= 10;
            //myCoins += 5;
        }
    }

    public void setHasWon(boolean hasWon) {
        this.hasWon = hasWon;
    }

    public void setPrize(int prize) {
        this.prize = prize;
    }

    //Getters
    public String getMyCoins() {
        return Integer.toString(myCoins);
    }

    public String getLines() {
        return Integer.toString(lines);
    }

    public String getBet() {
        return Integer.toString(bet);
    }

    public String getJackpot() {
        return Integer.toString(jackpot);
    }

    public boolean getHasWon() {
        return hasWon;
    }

    public String getPrize() {
        return Integer.toString(prize);
    }

    public void setJackpotWinCount(int count) {
        jackpotWinCount = count;
    }

    public int getJackpotWinCount() {
        return jackpotWinCount;
    }
    public void setMainActivity(DeluxeSlotActivity mainActivity) {
        this.slotActivity = mainActivity;
    }

}
