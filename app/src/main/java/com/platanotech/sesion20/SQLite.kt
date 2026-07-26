package com.platanotech.sesion20

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class SQLite(context: Context) :
    SQLiteOpenHelper(context, "Rfincas.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {


        db.execSQL(
            "CREATE TABLE fincas (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "usuario_id INTEGER," +
                    "nombre TEXT," +
                    "ubicacion TEXT," +
                    "nplantas TEXT," +
                    "direccion TEXT," +
                    "area TEXT)"
        )

        // tabla usuario
        db.execSQL(
            "CREATE TABLE usuario (" +


                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "nombre TEXT," +
                    "telefono TEXT," +
                    "correo TEXT ," +
                    "password TEXT ," +
                    "imagen_p BLOB," +
                    "municipio_residencia TEXT," +
                    "tipo_login TEXT)"




        )

        db.execSQL(
            "CREATE TABLE fertilizacion (" +

                    "usuario_id INTEGER," +
                    "finca_id INTEGER,"+
                    "valor INTEGER," +
                    "plantas INTEGER," +
                    "fecha TEXT,"+
                    "notas TEXT," +
                    "imagen BLOB)"





        )

        db.execSQL(
            "CREATE TABLE embolse (" +

                    "usuario_id INTEGER," +
                    "finca_id INTEGER,"+
                    "valor INTEGER," +
                    "plantas INTEGER," +
                    "fecha TEXT,"+
                    "fecha_cosecha TEXT,"+
                    "distintivo TEXT,"+
                    "estado TEXT DEFAULT 'activo',"+
                    "notas TEXT," +
                    "imagen BLOB)"
        )

        db.execSQL(
            "CREATE TABLE siembra (" +


                    "usuario_id INTEGER," +
                    "finca_id INTEGER,"+
                    "valor INTEGER," +
                    "plantas INTEGER," +
                    "fecha TEXT,"+
                    "notas TEXT," +
                    "imagen BLOB)"
        )

        db.execSQL(

            "CREATE TABLE cosecha (" +


                    "usuario_id INTEGER," +
                    "finca_id INTEGER,"+
                    "valor INTEGER," +
                    "plantas INTEGER," +
                    "peso REAL," +
                    "distintivo TEXT,"+
                    "fecha TEXT,"+
                    "notas TEXT," +
                    "imagen BLOB)"
        )

        db.execSQL(
            "CREATE TABLE otras_actividades (" +

                    "usuario_id INTEGER," +
                    "finca_id INTEGER,"+
                    "valor INTEGER," +
                    "plantas INTEGER," +
                    "tipo TEXT," +
                    "fecha TEXT,"+
                    "notas TEXT," +
                    "imagen BLOB)"
        )




    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {



        db.execSQL("DROP TABLE IF EXISTS fincas")
        db.execSQL("DROP TABLE IF EXISTS usuario")
        db.execSQL("DROP TABLE IF EXISTS fertilizacion")
        db.execSQL("DROP TABLE IF EXISTS embolse")
        db.execSQL("DROP TABLE IF EXISTS siembra")
        db.execSQL("DROP TABLE IF EXISTS otras_actividades")

        onCreate(db)

    }
}