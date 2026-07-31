package com.cleanarchitecture.application.abstractions.messaging;

import com.cleanarchitecture.sharedkernel.Result;

public interface QueryHandler<TQuery extends Query<TResponse>, TResponse> {

    Result<TResponse> handle(TQuery query);
}
