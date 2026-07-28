package com.example.nova.managers

import android.content.Context
import android.provider.ContactsContract

object ContactManager {

    fun findContactNumber(
        context: Context,
        name: String
    ): String? {

        val cursor =
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                null
            )

        cursor?.use {

            while (it.moveToNext()) {

                val contactName =
                    it.getString(
                        it.getColumnIndexOrThrow(
                            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
                        )
                    )

                val phoneNumber =
                    it.getString(
                        it.getColumnIndexOrThrow(
                            ContactsContract.CommonDataKinds.Phone.NUMBER
                        )
                    )

                if (
                    contactName.lowercase()
                        .contains(name.lowercase())
                ) {
                    return phoneNumber
                }
            }
        }

        return null
    }

    fun findContactName(
        context: Context,
        phoneNumber: String
    ): String? {

        val cursor =
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                null
            )

        cursor?.use {

            while (it.moveToNext()) {

                val contactName =
                    it.getString(
                        it.getColumnIndexOrThrow(
                            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
                        )
                    )

                val storedNumber =
                    it.getString(
                        it.getColumnIndexOrThrow(
                            ContactsContract.CommonDataKinds.Phone.NUMBER
                        )
                    )

                val cleanStored =
                    storedNumber.replace(
                        Regex("[^0-9]"),
                        ""
                    )

                val cleanIncoming =
                    phoneNumber.replace(
                        Regex("[^0-9]"),
                        ""
                    )

                if (
                    cleanStored.endsWith(
                        cleanIncoming.takeLast(10)
                    )
                ) {
                    return contactName
                }
            }
        }

        return null
    }
}