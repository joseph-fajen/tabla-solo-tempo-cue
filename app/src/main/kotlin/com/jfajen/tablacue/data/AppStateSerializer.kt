package com.jfajen.tablacue.data

import androidx.datastore.core.Serializer
import com.jfajen.tablacue.AppStateProto
import java.io.InputStream
import java.io.OutputStream

/**
 * Proto DataStore serializer for AppStateProto.
 */
object AppStateSerializer : Serializer<AppStateProto> {
    override val defaultValue: AppStateProto = AppStateProto.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): AppStateProto {
        return AppStateProto.parseFrom(input)
    }

    override suspend fun writeTo(t: AppStateProto, output: OutputStream) {
        t.writeTo(output)
    }
}
