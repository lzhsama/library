import {defineStore} from "pinia";

export const useCounterStore = defineStore("counterState" ,{
    state:()=>{
        return{
            articleCounter:0,
            commentCounter:0,
            timerId: null as ReturnType<typeof setInterval> | null,
            articleCounterEnabled:false,
            commentCounterEnabled:false,
            interval:1000,
        }
    },
    getters:{},
    actions:{
        resetCounter(){
            this.articleCounter = 0
            this.commentCounter = 0
        },
        incrementArticleCounter(){
            this.articleCounter++
        },
        incrementCommentCOunter(){
            this.commentCounter++
        },
        timeArticleCounter(){
            if(this.articleCounterEnabled){
                this.incrementArticleCounter()
            }
        },
        timeCommentCounter(){
            if(this.commentCounterEnabled){
                this.incrementCommentCOunter()
            }
        },
        setArticleCounterEnabled(status = true){
            this.articleCounterEnabled = status
        },
        setCommentCounterEnabled(status=true){
            this.commentCounterEnabled = status
        },
        incrementTimeCounter(){
            this.timeArticleCounter()
            this.timeCommentCounter()
        },
        setInterval(interval = 1000){
            this.interval = interval
            this.stopTimer()
            this.startTimer()
        },
        startTimer(){
            this.timerId = setInterval((): void =>
            this.incrementTimeCounter(),this.interval)
        },
        stopTimer(){
            if (this.timerId !== null) {
                clearInterval(this.timerId);
            }
        }
    },
    persist:true,
})