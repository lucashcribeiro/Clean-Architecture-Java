package com.cleanarchitecture.application.abstractions.messaging;

import com.cleanarchitecture.sharedkernel.Result;

public interface CommandHandler<TCommand extends Command<TResponse>, TResponse> {

    Result<TResponse> handle(TCommand command);
}
