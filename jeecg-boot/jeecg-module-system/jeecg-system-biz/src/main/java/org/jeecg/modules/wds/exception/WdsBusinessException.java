package org.jeecg.modules.wds.exception;

/**
 * 票务业务异常：由全局异常处理器转换为 Result.error(message)，同时触发 @Transactional 回滚。
 */
public class WdsBusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public WdsBusinessException(String message) {
        super(message);
    }

    public WdsBusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
