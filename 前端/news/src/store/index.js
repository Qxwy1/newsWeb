import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

export default new Vuex.Store({
    state: {
        user: null,
        token: localStorage.getItem('token') || ''
    },
    mutations: {
        SET_USER(state, user) {
            state.user = user
        },
        SET_TOKEN(state, token) {
            state.token = token
            localStorage.setItem('token', token)
        },
        LOGOUT(state) {
            state.user = null
            state.token = ''
            localStorage.removeItem('token')
        }
    },
    actions: {
        login({ commit }, payload) {
            // payload 应该包含 { userData, token }
            commit('SET_USER', payload.userData)
            commit('SET_TOKEN', payload.token)
        },
        logout({ commit }) {
            commit('LOGOUT')
        }
    },
    getters: {
        isAuthenticated: state => !!state.token,
        currentUser: state => state.user
    }
})