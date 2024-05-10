package com.sterling.generatePdf;

import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.itextpdf.text.Document;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

public class GeneratePdg {
	static Connection con = DataBaseConnection.getConnectivity();

	public static void main(String[] args) {

		PreparedStatement ps = null;
		String fileName = "D:\\" + (int) Math.random() * 10000000 + ".pdf";
		Document document = new Document();

		try {
			PdfWriter.getInstance(document, new FileOutputStream(fileName));
			ps = con.prepareStatement("select * from transactionhistory where accountnumber='IPB7000220006'");
			ResultSet rs = ps.executeQuery();
			document.open();
			PdfPTable table = new PdfPTable(7);

			table.addCell("Account Number");
			table.addCell("Date");
			table.addCell("Withdrawal");
			table.addCell("Deposit");
			table.addCell("Transaction Id");
			table.addCell("Recieved From");
			table.addCell("Send to");
			table.setHeaderRows(1);
			while (rs.next()) {
				table.addCell(rs.getString(1));
				table.addCell(rs.getString(2));
				table.addCell(rs.getDouble(3) + "");
				table.addCell(rs.getDouble(4) + "");
				table.addCell(rs.getString(5));
				table.addCell(rs.getString(6));
				table.addCell(rs.getString(7));

			}

			document.add(table);
			document.close();

		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println("finsished");
	}

}
