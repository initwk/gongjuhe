uni.addInterceptor({
  returnValue(res) {
    if (!(!!res && (typeof res === 'object' || typeof res === 'function') && typeof res.then === 'function')) {
      return res
    }
    return new Promise((resolve, reject) => {
      res.then((res) => {
        if (res && res[0] && res[0].errMsg) {
          const errMsg = res[0].errMsg
          if (errMsg.indexOf(':ok') > -1) {
            resolve(res[1])
          } else if (errMsg.indexOf(':fail') > -1 || errMsg.indexOf(':cancel') > -1) {
            reject(res[0])
          } else {
            resolve(res)
          }
        } else {
          resolve(res)
        }
      })
    })
  }
})
