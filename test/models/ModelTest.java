package models;

import libraries.connectionInfo;
import libraries.matrices;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.*;

/** Needs a throwaway MySQL server. Creates and drops the database dbbrowser_test. */
public class ModelTest {
	private final model model = new model();
	private Connection connection;

	@Before
	public void createTable() throws SQLException {
		connection = DriverManager.getConnection(System.getenv("TEST_DB_URL"), "root", System.getenv("TEST_DB_PASSWORD"));
		execute("CREATE DATABASE dbbrowser_test");
		connectionInfo.setDatabase("dbbrowser_test");
		// "order" is a reserved word, so this also proves that names are quoted.
		execute("CREATE TABLE dbbrowser_test.`order` (id CHAR(5) PRIMARY KEY, `group` VARCHAR(50), note VARCHAR(50))");
		insert("00012", "first", "keep");
		insert("12", "second", "keep");
	}

	@After
	public void dropDatabase() throws SQLException {
		execute("DROP DATABASE dbbrowser_test");
		connection.close();
	}

	@Test
	public void updateStoresQuotesAndSqlAsPlainText() throws SQLException {
		String text = "O'Reilly', note='changed";
		model.update(connection, "order", fields("group", text), "id", "12");
		assertEquals("00012|first|keep;12|" + text + "|keep;", rows());
	}

	@Test
	public void deleteRemovesOnlyTheExactKey() throws SQLException {
		model.delete(connection, "order", "id", "12");
		assertEquals("00012|first|keep;", rows());
		model.delete(connection, "order", "id", "x' OR '1'='1");
		assertEquals("00012|first|keep;", rows());
	}

	@Test
	public void updateWithoutChangesDoesNothing() throws SQLException {
		model.update(connection, "order", new ArrayList<>(), "id", "12");
		assertEquals("00012|first|keep;12|second|keep;", rows());
	}

	@Test
	public void listsDatabasesAndTables() throws SQLException {
		ResultSet tables = model.tableList(connection);
		assertTrue(tables.next());
		assertEquals("order", tables.getString(1));
		boolean found = false;
		ResultSet databases = model.databaseList(connection);
		while (databases.next()) found |= databases.getString(1).equals("dbbrowser_test");
		assertTrue(found);
	}

	private void insert(String id, String group, String note) throws SQLException {
		model.insert(connection, "order", new ArrayList<>(Arrays.asList(
				new matrices("id", id), new matrices("group", group), new matrices("note", note))));
	}

	private static ArrayList<matrices> fields(String name, String value) {
		return new ArrayList<>(Arrays.asList(new matrices(name, value)));
	}

	private String rows() throws SQLException {
		StringBuilder rows = new StringBuilder();
		ResultSet result = model.tableData(connection, "order");
		while (result.next())
			rows.append(result.getString(1)).append('|').append(result.getString(2)).append('|').append(result.getString(3)).append(';');
		return rows.toString();
	}

	private void execute(String sql) throws SQLException {
		try (Statement statement = connection.createStatement()) {
			statement.execute(sql);
		}
	}
}
