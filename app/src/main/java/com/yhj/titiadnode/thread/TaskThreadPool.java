package com.yhj.titiadnode.thread;

import com.yhj.titiadnode.utils.LogUtils;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class TaskThreadPool {
    /**
     * 获取当前的 CPU 核数
     */
    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();

    /**
     * 线程池核心线程数
     * 线程池中最少 2 个线程 , 最多 5 个线程 ,
     * 最好是选择 CPU 核数 - 1 个 , 避免后台任务使 CPU 性能饱和
     */
    private static final int CORE_POOL_SIZE = Math.max(2, Math.min(CPU_COUNT - 1, 5)) * 5;
    private static final String TAG = "TaskThreadPool";

    private TaskThreadPool() {
    }

    private static TaskThreadPool instance = new TaskThreadPool();
    private ThreadPoolProxy longPoolProxy;

    public static TaskThreadPool getInstance() {
        return instance;
    }

    /**
     * 长线程池
     *
     * @return
     */
    public synchronized ThreadPoolProxy createPool() {
        if (longPoolProxy == null) {
            //(int corePoolSize 线程池大小, int maximumPoolSize 最大值, long keepAliveTime 存活时间)
            LogUtils.i(TAG, "createPool " + CORE_POOL_SIZE);
            longPoolProxy = new ThreadPoolProxy(CORE_POOL_SIZE, 120, 3000);
        }
        return longPoolProxy;
    }


    public class ThreadPoolProxy {
        private ThreadPoolExecutor pool;
        private int corePoolSize; //线程数
        private int maximumPoolSize; //线程满了后额外开的线程窗口
        private long keepAliveTime;//没有线程执行时存活时间

        public ThreadPoolProxy(int corePoolSize, int maximumPoolSize, long keepAliveTime) {
            this.corePoolSize = corePoolSize;
            this.maximumPoolSize = maximumPoolSize;
            this.keepAliveTime = keepAliveTime;
        }

        /**
         * 执行线程
         *
         * @param runnable
         */
        public void execute(Runnable runnable) {
            if (pool == null) {
                //最多可有多少个线程排队
                BlockingQueue<Runnable> workQueue = new LinkedBlockingQueue<Runnable>(25);
                pool = new ThreadPoolExecutor(corePoolSize, maximumPoolSize, keepAliveTime, TimeUnit.MILLISECONDS, workQueue);
            }
            pool.execute(runnable);
        }

        /**
         * 取消线程
         *
         * @param runnable
         */
        public void cancel(Runnable runnable) {
            if (pool != null) {
                pool.remove(runnable);
            }
        }
    }
}
