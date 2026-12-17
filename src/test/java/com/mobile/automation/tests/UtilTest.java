package com.mobile.automation.tests;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertThrows;
import static org.testng.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.mobile.automation.util.Util;

/**
 * Unit tests of {@link Util}. They need no device, so this class does not extend BaseTestSuite
 * (which starts an Appium session) and runs in its own suite, UnitTestSuite.xml.
 */
public class UtilTest {

	// A new empty folder for every test
	private Path folder;

	@BeforeMethod
	public void createFolder() throws IOException {
		folder = Files.createTempDirectory("util-test");
	}

	@AfterMethod(alwaysRun = true)
	public void deleteFolder() throws IOException {
		Util.deleteAllFilesFromFolder(folder.toString());
		Files.deleteIfExists(folder);
	}

	/** Address, and what the unique address must look like. */
	@DataProvider
	public Object[][] addresses() {
		return new Object[][] {
				{ "name@gmail.com", "name\\+z[a-z]{10}@gmail\\.com" },
				// Came back unchanged, so not unique, when only "@gmail.com" was handled
				{ "name@example.com", "name\\+z[a-z]{10}@example\\.com" },
				{ "name@Gmail.com", "name\\+z[a-z]{10}@Gmail\\.com" },
				{ "name+old@mail.example.org", "name\\+old\\+z[a-z]{10}@mail\\.example\\.org" },
		};
	}

	@Test(dataProvider = "addresses")
	public void uniqueEmailGetsATagOnEveryDomain(String email, String expectedPattern) {
		String first = Util.generateUniqueEmail(email);

		assertTrue(first.matches(expectedPattern), first);
		assertNotEquals(Util.generateUniqueEmail(email), first, "two calls must give two addresses");
	}

	@DataProvider
	public Object[][] notAddresses() {
		return new Object[][] { { "" }, { "name" }, { "@example.com" }, { "name@" } };
	}

	@Test(dataProvider = "notAddresses")
	public void uniqueEmailRejectsTextThatIsNoAddress(String text) {
		assertThrows(IllegalArgumentException.class, () -> Util.generateUniqueEmail(text));
	}

	@Test
	public void randomNumberKeepsTheRequestedLength() {
		assertTrue(Util.getRandomNumber(6).matches("[0-9]{6}"));
		assertEquals(Util.getRandomNumber(0), "");
	}

	@Test
	public void csvIsSplitAtSemicolonsOnly() throws IOException {
		Path csv = Files.writeString(folder.resolve("data.csv"), "id;name\n1;Doe, Jane\n");

		List<String[]> rows = Util.readCSVFile(csv.toString());

		assertEquals(rows.size(), 2);
		assertEquals(rows.get(1), new String[] { "1", "Doe, Jane" });
		assertTrue(Util.isCSVFileContainData(csv.toString(), "Jane"));
		assertFalse(Util.isCSVFileContainData(csv.toString(), "John"));
	}

	@Test
	public void missingFilesAndFoldersAreEmptyNotAnError() {
		String missing = folder.resolve("missing").toString();

		assertTrue(Util.readCSVFile(missing).isEmpty());
		assertEquals(Util.getFilesCount(missing), 0);
		assertFalse(Util.checkFilesExist(missing, "a.txt"));
		assertFalse(Util.deleteAllFilesFromFolder(missing));
	}

	@Test
	public void emptyingAFolderDeletesItsFilesAndKeepsTheFolder() throws IOException {
		Files.writeString(folder.resolve("a.txt"), "a");
		Files.writeString(folder.resolve("b.txt"), "b");
		assertTrue(Util.checkFilesExist(folder.toString(), "a.txt"));
		assertEquals(Util.getFilesCount(folder.toString()), 2);

		assertTrue(Util.deleteAllFilesFromFolder(folder.toString()));

		assertEquals(Util.getFilesCount(folder.toString()), 0);
		assertTrue(Files.isDirectory(folder));
	}
}
