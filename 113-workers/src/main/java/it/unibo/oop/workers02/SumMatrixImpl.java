package it.unibo.oop.workers02;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

public class SumMatrixImpl implements SumMatrix {

    private final int nthread;

    public SumMatrixImpl(int n) {
        this.nthread = n;
    }

    @Override
    public double sum(double[][] matrix) {
        final int nRows = matrix.length;
        final int size = nRows % nthread + nRows / nthread;
        final List<Worker> list = new ArrayList<>(nthread);
        double sumT = 0;
        int numWorkers = nRows / size;
        if (nRows % size != 0) {
        numWorkers++;
        }

        //create the barrier
        final CyclicBarrier barrier = new CyclicBarrier(numWorkers + 1);

        //every worker has some rows of the matrix
        for(int i=0; i<nRows; i += size) {
            list.add(new Worker(matrix, i, size, barrier));
        }

        //start all the threads
        for(final Worker w : list) {
            w.start();
        }

        try {
            barrier.await();
        } catch(InterruptedException | BrokenBarrierException e) {
            Thread.currentThread().interrupt();
        }

        for(Worker W : list) {
            sumT += W.getSum();
        }

        return sumT;
    }

    private static class Worker implements Runnable {
        private final double[][] matrix;
        private final int start;
        private final int size;
        private final Thread thread;
        private final CyclicBarrier barrier;
        private double sum = 0;

        Worker(double[][] matrix, int start, int size, CyclicBarrier barrier) {
            this.matrix = matrix;
            this.start = start;
            this.size = size;
            this.barrier = barrier;
            this.thread = new Thread(this);
        }

        void start() {
            this.thread.start();
        }

        public synchronized double getSum() {
            return this.sum;
        }

        public synchronized void run() {
            for(int i=start; i <matrix.length && i < start + size; i++) {
                for(double d : this.matrix[i]) {
                    sum += d;
                }
            }

            try {
                barrier.await();
            } catch(InterruptedException | BrokenBarrierException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}