package com.example.vpnview.data

class UserCredentials {

        private var username: String = ""
        private var password: String = ""

        fun setCredentials(userName: String, password: String) {
            this.username = userName
            this.password = password
        }

        fun getUserName(): String {
            return username
        }

        fun getPassword(): String {
            return password
        }


}