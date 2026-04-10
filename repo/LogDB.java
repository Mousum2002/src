package repo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import com.generation.entities.HealthServiceLog;

public class LogDB
{
	private Connection conn;
	private final BlockingQueue<HealthServiceLog> logQueue = new LinkedBlockingQueue<>(1000);
	private final int BATCH_THRESHOLD = 50;
	private volatile boolean running = true;
	private Thread batchThread;

	public LogDB(Connection conn)
	{
		this.conn = conn;
		startBatchProcessor();
	}


	public boolean logSale(HealthServiceLog log)
	{
		return logQueue.offer(log);
	}

	private void startBatchProcessor()
	{
		batchThread = new Thread(() -> {
			List<HealthServiceLog> batch = new ArrayList<>(BATCH_THRESHOLD);
			while (running)
			{
				try
				{
					long start = System.currentTimeMillis();
					while (batch.size() < BATCH_THRESHOLD && System.currentTimeMillis() - start < 5000)
					{
						HealthServiceLog log = logQueue.poll(100, TimeUnit.MILLISECONDS);
						if (log != null)
							batch.add(log);
					}

					if (!batch.isEmpty())
					{
						executeBatch(batch);
						batch.clear();
					}
				} catch (InterruptedException e)
				{
					Thread.currentThread().interrupt();
					break;
				}
			}
		});
		batchThread.setDaemon(true);
		batchThread.start();
	}

	private void executeBatch(List<HealthServiceLog> batch)
	{
		String sql = "INSERT INTO health_service_logs (transaction_date, patient_ssn, description, price,appuntamento_id) "
				+ "VALUES (?, ?, ?, ?,?)";
		try (PreparedStatement stmt = conn.prepareStatement(sql))
		{
			conn.setAutoCommit(false);
			for (HealthServiceLog log : batch)
			{
				
				stmt.setObject(1, log.transactionDate());
				stmt.setString(2, log.patient().SSN()); 
				stmt.setString(3, log.description());
				stmt.setDouble(4, log.price());
				stmt.setInt(5, log.appuntamento().id());
				stmt.addBatch();
			}
			stmt.executeBatch();
			conn.commit();
			System.out.println("Logged " + batch.size() + " health service transactions");
		} catch (SQLException e)
		{
			System.err.println("Batch log failed: " + e.getMessage());
		}
	}

	public void shutdown() {
	    running = false;
	    if (batchThread != null) {    
	        try {
	            batchThread.join(0);
	        } catch (InterruptedException e) {
	            Thread.currentThread().interrupt();
	        }
	    }
	    List<HealthServiceLog> remaining = new ArrayList<>();
	    logQueue.drainTo(remaining);
	    if (!remaining.isEmpty()) {
	        executeBatch(remaining);
	    }
	}
}
