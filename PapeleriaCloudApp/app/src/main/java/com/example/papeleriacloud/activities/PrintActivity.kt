package com.example.papeleriacloud.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.storage.FirebaseStorage

class PrintActivity: AppCompatActivity(){ private var file:Uri?=null
    override fun onCreate(b:Bundle?){ super.onCreate(b)
        val root=LinearLayout(this); root.orientation=LinearLayout.VERTICAL; root.setPadding(28,28,28,28)
        val pages=EditText(this); pages.hint="Número de páginas"; pages.inputType=2; val color=RadioButton(this); color.text="Color $5 por página"; val bw=RadioButton(this); bw.text="Blanco y negro $2 por página"; bw.isChecked=true
        val choose=Button(this); choose.text="SUBIR PDF O IMAGEN"; val price=TextView(this); price.textSize=20f; val send=Button(this); send.text="ENVIAR A IMPRIMIR"
        listOf(pages,color,bw,choose,price,send).forEach{root.addView(it)}; setContentView(root)
        fun calc(){ val n=pages.text.toString().toIntOrNull()?:0; price.text="Precio exacto: ${'$'}${n * if(color.isChecked) 5 else 2}" }
        pages.setOnEditorActionListener{_,_,_->calc();true}; color.setOnClickListener{bw.isChecked=false;calc()}; bw.setOnClickListener{color.isChecked=false;calc()}
        choose.setOnClickListener{ startActivityForResult(Intent(Intent.ACTION_GET_CONTENT).setType("*/*"),7) }
        send.setOnClickListener{ val f=file; if(f==null) Toast.makeText(this,"Selecciona archivo",Toast.LENGTH_SHORT).show() else FirebaseStorage.getInstance().reference.child("impresiones/${System.currentTimeMillis()}").putFile(f).addOnSuccessListener{ Toast.makeText(this,"Archivo enviado",Toast.LENGTH_LONG).show() } }
    }
    override fun onActivityResult(r:Int,c:Int,d:Intent?){ super.onActivityResult(r,c,d); if(r==7&&c==Activity.RESULT_OK){ file=d?.data; Toast.makeText(this,"Archivo listo",Toast.LENGTH_SHORT).show() } }
}
