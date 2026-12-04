package com.kastik.apps.core.datastore.serializers

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import com.google.protobuf.InvalidProtocolBufferException
import com.kastik.apps.core.datastore.proto.BookmarksProto
import java.io.InputStream
import java.io.OutputStream

object BookmarksSerializer : Serializer<BookmarksProto> {
    override val defaultValue: BookmarksProto = BookmarksProto.getDefaultInstance()

    override suspend fun readFrom(input: InputStream): BookmarksProto {
        try {
            return BookmarksProto.parseFrom(input)
        } catch (exception: InvalidProtocolBufferException) {
            throw CorruptionException("Cannot read proto.", exception)
        }
    }

    override suspend fun writeTo(t: BookmarksProto, output: OutputStream) = t.writeTo(output)
}
