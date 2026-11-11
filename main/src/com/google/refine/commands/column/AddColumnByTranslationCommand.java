
package com.google.refine.commands.column;

import javax.servlet.http.HttpServletRequest;

import com.google.refine.browsing.EngineConfig;
import com.google.refine.commands.EngineDependentCommand;
import com.google.refine.model.AbstractOperation;
import com.google.refine.model.Project;
import com.google.refine.operations.cell.TextTransformOperation;
import com.google.refine.operations.column.ColumnAdditionByTranslationOperation;

public class AddColumnByTranslationCommand extends EngineDependentCommand {

    @Override
    protected AbstractOperation createOperation(Project project, HttpServletRequest request, EngineConfig engineConfig) {
        return new ColumnAdditionByTranslationOperation(engineConfig,
                request.getParameter("baseColumnName"), request.getParameter("newColumnName"),
                Integer.parseInt(request.getParameter("columnInsertIndex")), request.getParameter("source"),
                request.getParameter("target"), TextTransformOperation.stringToOnError(request.getParameter("onError")));
    }
}
