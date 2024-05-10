package com.sterling.generatePdf;

import java.sql.Connection;
import java.sql.DriverManager;

public class DataBaseConnection {

	public static Connection con;

	public static Connection getConnectivity() {
		try {
			Class.forName("com.mysql.jdbc.Driver");
			con = DriverManager.getConnection("jdbc:mysql://localhost:3306/bank", "root", "root");
			
		} catch (Exception e) {
			e.printStackTrace();
		}

		return con;
	}
}
