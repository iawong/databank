package com.example.databank;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.widget.Toast;

import java.util.ArrayList;

/**
 * This class creates the account and transactions database and
 * holds all the functions for getting/inserting/updating/deleting
 * account and transaction information
 */
public class DatabaseHelper extends SQLiteOpenHelper {
    private final Context context;
    private static final String DATABASE_NAME = "databank.db";
    private static final int DATABASE_VERSION = 3;
    private static final String TABLE_NAME_ACCOUNT = "accounts";
    private static final String COLUMN_ACCOUNT_ID = "account_id";
    private static final String COLUMN_ACCOUNT_NAME = "account_name";
    private static final String COLUMN_ACCOUNT_BALANCE = "balance";
    private static final String TABLE_NAME_TRANSACTION = "transactions";
    private static final String COLUMN_TRANSACTION_ID = "transaction_id";
    private static final String COLUMN_TRANSACTION_AMOUNT = "amount";
    private static final String COLUMN_TRANSACTION_DESCRIPTION = "description";
    private static final String COLUMN_TRANSACTION_DATE = "date";
    private static final String COLUMN_TRANSACTION_CATEGORY = "category";
    private static final String TABLE_NAME_CATEGORY = "categories";
    private static final String COLUMN_CATEGORY_ID = "category_id";
    private static final String COLUMN_CATEGORY_NAME = "category_name";
    private static final String TABLE_NAME_EXPECTED_SPENDING = "expected_spending";
    private static final String COLUMN_SPENDING_ID = "spending_id";
    private static final String COLUMN_SPENDING_NAME = "spending_name";
    private static final String COLUMN_SPENDING_AMOUNT = "spending_amount";
    private static final String COLUMN_SPENDING_DAY = "spending_day";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_ACCOUNTS_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_ACCOUNT + " (" +
            COLUMN_ACCOUNT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_ACCOUNT_NAME + " TEXT NOT NULL, " +
            COLUMN_ACCOUNT_BALANCE + " REAL NOT NULL);";

        String CREATE_TRANSACTIONS_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_TRANSACTION + " (" +
            COLUMN_TRANSACTION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_ACCOUNT_ID + " INTEGER NOT NULL, " +
            COLUMN_TRANSACTION_AMOUNT + " REAL NOT NULL, " +
            COLUMN_TRANSACTION_DESCRIPTION + " TEXT, " +
            COLUMN_TRANSACTION_DATE + " TEXT NOT NULL, " +
            COLUMN_TRANSACTION_CATEGORY + " TEXT, " +
            "FOREIGN KEY (" + COLUMN_ACCOUNT_ID + ") REFERENCES " + TABLE_NAME_ACCOUNT + " (" + COLUMN_ACCOUNT_ID + "));";

        String CREATE_INDEX_ON_DATE =
                "CREATE INDEX IF NOT EXISTS idx_transaction_date ON " + TABLE_NAME_TRANSACTION + " (" + COLUMN_ACCOUNT_ID +
                ", " + COLUMN_TRANSACTION_DATE + ");";

        String CREATE_CATEGORIES_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_CATEGORY + " (" +
            COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_CATEGORY_NAME + " TEXT NOT NULL UNIQUE);";

        String CREATE_EXPECTED_SPENDING_TABLE =
            "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_EXPECTED_SPENDING + " (" +
            COLUMN_SPENDING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COLUMN_SPENDING_NAME + " TEXT NOT NULL, " +
            COLUMN_SPENDING_AMOUNT + " INTEGER NOT NULL, " +
            COLUMN_SPENDING_DAY + " INTEGER NOT NULL);";

        db.execSQL(CREATE_ACCOUNTS_TABLE);
        db.execSQL(CREATE_TRANSACTIONS_TABLE);
        db.execSQL(CREATE_INDEX_ON_DATE);
        db.execSQL(CREATE_CATEGORIES_TABLE);
        db.execSQL(CREATE_EXPECTED_SPENDING_TABLE);
        seedDefaultCategories(db);
    }

    private void seedDefaultCategories(SQLiteDatabase db) {
        String[] defaultCategories = {
            "Automotive", "Account Transfer", "Bills & Utilities", "Cash Deposit",
            "Cash Withdraw", "Credit Card Payment", "Education", "Entertainment",
            "Food & Drinks", "Gas", "Groceries", "Health & wellness",
            "Home", "Investment", "Other", "Paycheck",
            "Personal", "Professional Services", "Shopping", "Travel"
        };
        for (String cat : defaultCategories) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_CATEGORY_NAME, cat);
            db.insertWithOnConflict(TABLE_NAME_CATEGORY, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("ALTER TABLE " + TABLE_NAME_ACCOUNT + " RENAME TO " + TABLE_NAME_ACCOUNT + "_old");
        db.execSQL("ALTER TABLE " + TABLE_NAME_TRANSACTION + " RENAME TO " + TABLE_NAME_TRANSACTION + "_old");

        onCreate(db);

        db.execSQL("INSERT INTO " + TABLE_NAME_ACCOUNT + " (" + COLUMN_ACCOUNT_ID + ", " + COLUMN_ACCOUNT_NAME + ", " + COLUMN_ACCOUNT_BALANCE + ") " +
                "SELECT " + COLUMN_ACCOUNT_ID + ", " + COLUMN_ACCOUNT_NAME + ", " + COLUMN_ACCOUNT_BALANCE + " FROM " + TABLE_NAME_ACCOUNT + "_old");

        db.execSQL("INSERT INTO " + TABLE_NAME_TRANSACTION + " (" + COLUMN_TRANSACTION_ID + ", " + COLUMN_ACCOUNT_ID + ", " + COLUMN_TRANSACTION_AMOUNT +
                ", " + COLUMN_TRANSACTION_DESCRIPTION + ", " + COLUMN_TRANSACTION_DATE + ", " + COLUMN_TRANSACTION_CATEGORY + ") " +
                "SELECT " + COLUMN_TRANSACTION_ID + ", " + COLUMN_ACCOUNT_ID + ", " + COLUMN_TRANSACTION_AMOUNT + ", " + COLUMN_TRANSACTION_DESCRIPTION +
                ", " + COLUMN_TRANSACTION_DATE + ", " + COLUMN_TRANSACTION_CATEGORY + " FROM " + TABLE_NAME_TRANSACTION + "_old");

        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_ACCOUNT + "_old");
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME_TRANSACTION + "_old");

        if (oldVersion < newVersion) {
            String CREATE_CATEGORIES_TABLE =
                    "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_CATEGORY + " (" +
                            COLUMN_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            COLUMN_CATEGORY_NAME + " TEXT NOT NULL UNIQUE);";
            db.execSQL(CREATE_CATEGORIES_TABLE);
            seedDefaultCategories(db);

            String CREATE_EXPECTED_SPENDING_TABLE =
                    "CREATE TABLE IF NOT EXISTS " + TABLE_NAME_EXPECTED_SPENDING + " (" +
                            COLUMN_SPENDING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                            COLUMN_SPENDING_NAME + " TEXT NOT NULL, " +
                            COLUMN_SPENDING_AMOUNT + " INTEGER NOT NULL, " +
                            COLUMN_SPENDING_DAY + " INTEGER NOT NULL);";
            db.execSQL(CREATE_EXPECTED_SPENDING_TABLE);
        }
    }

    long addAccount(String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_ACCOUNT_NAME, name);
        values.put(COLUMN_ACCOUNT_BALANCE, 0);

        long resultCode = db.insert(TABLE_NAME_ACCOUNT, null, values);

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to insert account: " + name, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Added account: " + name, Toast.LENGTH_SHORT).show();
        }

        return resultCode;
    }

    long addTransaction(int accountId, int amount, String description, String date, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_ACCOUNT_ID, accountId);
        values.put(COLUMN_TRANSACTION_AMOUNT, amount);
        values.put(COLUMN_TRANSACTION_DESCRIPTION, description);
        values.put(COLUMN_TRANSACTION_DATE, date);
        values.put(COLUMN_TRANSACTION_CATEGORY, category);

        long resultCode = db.insert(TABLE_NAME_TRANSACTION, null, values);

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to insert transaction amount: " + amount, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Added transaction amount: " + amount, Toast.LENGTH_SHORT).show();
        }

        // grab the account row by accountId and add transaction amount to the account balance
        Cursor account = getAccount(accountId);
        account.moveToFirst();
        int balance = account.getInt(2) + amount;
        updateAccountBalance(accountId, balance);
        account.close();
        return resultCode;
    }

    void updateAccount(int accountId, String name) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_ACCOUNT_NAME, name);

        int resultCode = db.update(TABLE_NAME_ACCOUNT, values, COLUMN_ACCOUNT_ID + " = ?", new String[]{String.valueOf(accountId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to update account: " + name, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Updated account: " + name, Toast.LENGTH_SHORT).show();
        }
    }

    void updateAccountBalance(int accountId, int balance) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_ACCOUNT_BALANCE, balance);

        int resultCode = db.update(TABLE_NAME_ACCOUNT, values, COLUMN_ACCOUNT_ID + " = ?", new String[]{String.valueOf(accountId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to update account balance", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Updated account balance amount", Toast.LENGTH_SHORT).show();
        }
    }

    void updateTransaction(int accountId, int transactionId, int newAmount, String description, String date, String category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        Cursor transaction = getTransactionAmount(accountId, transactionId);

        transaction.moveToFirst();
        int curAmount = transaction.getInt(0);

        values.put(COLUMN_TRANSACTION_AMOUNT, newAmount);
        values.put(COLUMN_TRANSACTION_DESCRIPTION, description);
        values.put(COLUMN_TRANSACTION_DATE, date);
        values.put(COLUMN_TRANSACTION_CATEGORY, category);

        int resultCode = db.update(TABLE_NAME_TRANSACTION, values, COLUMN_TRANSACTION_ID + " = ?", new String[]{String.valueOf(transactionId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to update transaction", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Updated transaction", Toast.LENGTH_SHORT).show();
        }

        // grab the account row by accountId and add transaction newAmount to the account balance
        Cursor account = getAccount(accountId);
        account.moveToFirst();
        int balance = account.getInt(2) + newAmount - curAmount;
        updateAccountBalance(accountId, balance);
        account.close();
    }

    void deleteAccount(int accountId) {
        SQLiteDatabase db = this.getWritableDatabase();

        int resultCode = db.delete(TABLE_NAME_ACCOUNT, COLUMN_ACCOUNT_ID + " = ?", new String[]{String.valueOf(accountId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to delete account", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Deleted account", Toast.LENGTH_SHORT).show();
        }

        deleteAccountTransactions(accountId);
    }

    void deleteAccountTransactions(int accountId) {
        SQLiteDatabase db = this.getWritableDatabase();

        int resultCode = db.delete(TABLE_NAME_TRANSACTION, COLUMN_ACCOUNT_ID + " = ?", new String[]{String.valueOf(accountId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to delete all account transactions", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Deleted all account transactions", Toast.LENGTH_SHORT).show();
        }
    }

    void deleteTransaction(int accountId, int transactionId, int amount) {
        SQLiteDatabase db = this.getWritableDatabase();

        int resultCode = db.delete(TABLE_NAME_TRANSACTION, COLUMN_TRANSACTION_ID + " = ?", new String[]{String.valueOf(transactionId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to delete transaction", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Deleted transaction", Toast.LENGTH_SHORT).show();
        }

        // grab the account row by accountId and subtract the transaction amount from the account balance
        Cursor account = getAccount(accountId);
        account.moveToFirst();
        int balance = account.getInt(2) - amount;
        updateAccountBalance(accountId, balance);
        account.close();
    }

    void deleteAll() {
        SQLiteDatabase db = this.getWritableDatabase();

        int resultCodeAccount = db.delete(TABLE_NAME_ACCOUNT, null, null);

        if (resultCodeAccount == -1) {
            Toast.makeText(context, "Failed to delete all accounts", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Deleted all accounts", Toast.LENGTH_SHORT).show();
        }

        int resultCodeTransaction = db.delete(TABLE_NAME_TRANSACTION, null, null);

        if (resultCodeTransaction == -1) {
            Toast.makeText(context, "Failed to delete all transactions", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Deleted all transactions", Toast.LENGTH_SHORT).show();
        }
    }

    Cursor getAllAccounts() {
        String query = "SELECT * FROM " + TABLE_NAME_ACCOUNT;
        return executeQuery(query);
    }

    Cursor getAccount(int accountId) {
        String query = "SELECT * FROM " + TABLE_NAME_ACCOUNT +
                " WHERE " + COLUMN_ACCOUNT_ID + " = ? ";
        SQLiteDatabase db = this.getReadableDatabase();

        if (db != null) {
            return db.rawQuery(query, new String[] {String.valueOf(accountId)});
        }

        return null;
    }

    Cursor getAccountTransactions(int accountId, int limit, int offset) {
        String query = "SELECT * FROM " + TABLE_NAME_TRANSACTION +
                " WHERE " + COLUMN_ACCOUNT_ID + " = ? " +
                " ORDER BY " + COLUMN_TRANSACTION_DATE + " DESC " +
                " LIMIT ? OFFSET ?";
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;

        if (db != null) {
            cursor = db.rawQuery(query, new String[] {
                    String.valueOf(accountId),
                    String.valueOf(limit),
                    String.valueOf(offset)
            });
        }

        return cursor;
    }

    Cursor summarizeAllTransactionsByCategory() {
        String query = "SELECT " + COLUMN_TRANSACTION_CATEGORY + ", SUM(" + COLUMN_TRANSACTION_AMOUNT + ") " +
                " FROM " + TABLE_NAME_TRANSACTION +
                " WHERE " + COLUMN_TRANSACTION_AMOUNT + " < 0" +
                " GROUP BY " + COLUMN_TRANSACTION_CATEGORY;
        return executeQuery(query);
    }

    Cursor summarizeTransactionsByCategoryAndDate(String from, String to) {
        String query = "SELECT " + COLUMN_TRANSACTION_CATEGORY + ", SUM(" + COLUMN_TRANSACTION_AMOUNT + ") " +
                " FROM " + TABLE_NAME_TRANSACTION +
                " WHERE " + COLUMN_TRANSACTION_DATE + " >= ?" +
                " AND " + COLUMN_TRANSACTION_DATE + " <= ?" +
                " AND " + COLUMN_TRANSACTION_AMOUNT + " < 0" +
                " GROUP BY " + COLUMN_TRANSACTION_CATEGORY;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        if (db != null) {
            cursor = db.rawQuery(query, new String[]{from, to});
        }

        return cursor;
    }

    Cursor getTransactionsByCategoryAndDate(String category, String from, String to) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        if (db != null) {
            if (from != null && !from.isEmpty() && to != null && !to.isEmpty()) {
                String query = "SELECT * FROM " + TABLE_NAME_TRANSACTION +
                        " WHERE " + COLUMN_TRANSACTION_CATEGORY + " = ?" +
                        " AND " + COLUMN_TRANSACTION_DATE + " >= ?" +
                        " AND " + COLUMN_TRANSACTION_DATE + " <= ?" +
                        " ORDER BY " + COLUMN_TRANSACTION_DATE + " DESC";
                cursor = db.rawQuery(query, new String[]{category, from, to});
            } else {
                String query = "SELECT * FROM " + TABLE_NAME_TRANSACTION +
                        " WHERE " + COLUMN_TRANSACTION_CATEGORY + " = ?" +
                        " ORDER BY " + COLUMN_TRANSACTION_DATE + " DESC";
                cursor = db.rawQuery(query, new String[]{category});
            }
        }
        return cursor;
    }

    Cursor getTransactionAmount(int accountId, int transactionId) {
        String query = "SELECT " + COLUMN_TRANSACTION_AMOUNT +
                " FROM " + TABLE_NAME_TRANSACTION +
                " WHERE " + COLUMN_TRANSACTION_ID + " = ?" +
                " AND " + COLUMN_ACCOUNT_ID + " = ?";
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;

        if (db != null) {
            cursor = db.rawQuery(query, new String[]{
                    String.valueOf(transactionId),
                    String.valueOf(accountId)});
        }

        return cursor;
    }

    /**
     * Returns a cursor object with the query results from the SQL
     * @param sql the SQL string to execute
     * @return a cursor object containing the query results
     */
    Cursor executeQuery(String sql) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = null;

        if (db != null) {
            cursor = db.rawQuery(sql, null);
        }

        return cursor;
    }

    Cursor getAllCategories() {
        String query = "SELECT * FROM " + TABLE_NAME_CATEGORY + " ORDER BY " + COLUMN_CATEGORY_NAME + " ASC";
        return executeQuery(query);
    }

    ArrayList<String> getAllCategoryNames() {
        ArrayList<String> names = new ArrayList<>();
        Cursor cursor = getAllCategories();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                names.add(cursor.getString(1));
            }
            cursor.close();
        }
        if (names.isEmpty()) {
            names.add("Other");
        }
        return names;
    }

    long addCategory(String categoryName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_CATEGORY_NAME, categoryName);

        long resultCode = db.insertWithOnConflict(TABLE_NAME_CATEGORY, null, values, SQLiteDatabase.CONFLICT_IGNORE);

        if (resultCode == -1) {
            Toast.makeText(context, "Category already exists or failed to add", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Added category: " + categoryName, Toast.LENGTH_SHORT).show();
        }

        return resultCode;
    }

    void deleteCategory(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int resultCode = db.delete(TABLE_NAME_CATEGORY, COLUMN_CATEGORY_ID + " = ?", new String[]{String.valueOf(categoryId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to delete category", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Deleted category", Toast.LENGTH_SHORT).show();
        }
    }

    Cursor getAllExpectedSpending() {
        String query = "SELECT * FROM " + TABLE_NAME_EXPECTED_SPENDING + " ORDER BY " + COLUMN_SPENDING_DAY + " ASC";
        return executeQuery(query);
    }

    Cursor searchTransactionsByDescription(String keyword) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = null;
        if (db != null) {
            String query = "SELECT t.*, a." + COLUMN_ACCOUNT_NAME + " FROM " + TABLE_NAME_TRANSACTION + " t " +
                    "JOIN " + TABLE_NAME_ACCOUNT + " a ON t." + COLUMN_ACCOUNT_ID + " = a." + COLUMN_ACCOUNT_ID + " " +
                    "WHERE t." + COLUMN_TRANSACTION_DESCRIPTION + " LIKE ? " +
                    "ORDER BY t." + COLUMN_TRANSACTION_DATE + " DESC";
            cursor = db.rawQuery(query, new String[]{"%" + keyword + "%"});
        }
        return cursor;
    }

    void recalculateAllAccountBalances() {
        SQLiteDatabase db = this.getWritableDatabase();
        int updatedCount = 0;

        String query = "SELECT a." + COLUMN_ACCOUNT_ID + ", a." + COLUMN_ACCOUNT_BALANCE + ", COALESCE(SUM(t." + COLUMN_TRANSACTION_AMOUNT + "), 0) " +
                "FROM " + TABLE_NAME_ACCOUNT + " a " +
                "LEFT JOIN " + TABLE_NAME_TRANSACTION + " t ON a." + COLUMN_ACCOUNT_ID + " = t." + COLUMN_ACCOUNT_ID + " " +
                "GROUP BY a." + COLUMN_ACCOUNT_ID;

        Cursor cursor = db.rawQuery(query, null);
        while (cursor.moveToNext()) {
            int accountId = cursor.getInt(0);
            int currentBalance = cursor.getInt(1);
            int calculatedBalance = cursor.getInt(2);

            if (currentBalance != calculatedBalance) {
                updateAccountBalance(accountId, calculatedBalance);
                updatedCount++;
            }
        }
        cursor.close();

        Toast.makeText(context, "Recalculated balances for " + updatedCount + " account(s)", Toast.LENGTH_LONG).show();
    }

    long addExpectedSpending(String name, int amount, int day) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SPENDING_NAME, name);
        values.put(COLUMN_SPENDING_AMOUNT, amount);
        values.put(COLUMN_SPENDING_DAY, day);

        long resultCode = db.insert(TABLE_NAME_EXPECTED_SPENDING, null, values);

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to add expected spending", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Added expected spending: " + name, Toast.LENGTH_SHORT).show();
        }

        return resultCode;
    }

    void deleteExpectedSpending(int spendingId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int resultCode = db.delete(TABLE_NAME_EXPECTED_SPENDING, COLUMN_SPENDING_ID + " = ?", new String[]{String.valueOf(spendingId)});

        if (resultCode == -1) {
            Toast.makeText(context, "Failed to delete expected spending", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(context, "Deleted expected spending", Toast.LENGTH_SHORT).show();
        }
    }
}
